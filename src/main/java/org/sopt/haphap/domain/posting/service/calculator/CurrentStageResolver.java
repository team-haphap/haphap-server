package org.sopt.haphap.domain.posting.service.calculator;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.sopt.haphap.domain.posting.code.PostingErrorCode;
import org.sopt.haphap.domain.posting.domain.Posting;
import org.sopt.haphap.domain.posting.domain.PostingStage;
import org.sopt.haphap.domain.posting.domain.StageType;
import org.sopt.haphap.domain.posting.dto.projection.PostingStageFlatProjection;
import org.sopt.haphap.domain.posting.repository.PostingRepository;
import org.sopt.haphap.domain.posting.repository.PostingStageRepository;
import org.sopt.haphap.global.exception.CustomException;
import org.springframework.stereotype.Component;

// 현재 진행 전형 판정을 담당 (재사용). Posting.currentStage/isClosed() 기반 신정책.
//
// 화면의 [현재 전형]은 "마지막으로 결과가 확정(합격 승인)된 전형"이고, 아직 아무 전형도 확정 전이면 첫 전형이다.
// Posting.currentStage는 "발표 대기 중인 전형"(= D-day 칩 대상)이라 확정된 전형보다 한 칸 앞에 있으므로
// 그 바로 앞 전형을 보여준다. 단 currentStage가 첫 전형이면(앞 전형 없음) 그대로,
// 최종합격이 승인됐으면(movedAt 기록됨, CurrentStageMover) 최종합격 그대로.
@Component
@RequiredArgsConstructor
public class CurrentStageResolver {

    private final PostingRepository postingRepository;
    private final PostingStageRepository postingStageRepository;

    // 현재 진행 여부
    public String resolveCurrentState(Long postingId) {
        return resolveCurrentStageState(findPosting(postingId)).label();
    }

    // 공고 상세용: [현재 전형] 표시 문구와 그 전형 id(실시간 제보 필터용)를 전형 목록 한 번 조회로 함께 계산.
    // currentStage가 없으면 stageId는 null
    public CurrentStageState resolveCurrentStageState(Posting posting) {
        PostingStage current = posting.getCurrentStage();
        if (current == null) {
            return new CurrentStageState("진행 예정", null);
        }

        // 마감은 최종합격 확정 이후에만 되므로(Posting.isClosed) 이 분기 안에서만 판단하면 된다
        if (isFinalPassConfirmed(current)) {
            return new CurrentStageState(posting.isClosed() ? "마감" : current.getName() + " 진행 중", current.getId());
        }
        return previousStage(postingStageRepository.findFlatByPostingIds(List.of(posting.getId())), current)
                .map(previous -> new CurrentStageState(previous.getName() + " 진행 중", previous.getStageId()))
                .orElseGet(() -> new CurrentStageState(current.getName() + " 진행 중", current.getId()));
    }

    public record CurrentStageState(String label, Long stageId) {}

    public String resolveCurrentStageName(Long postingId) {
        Posting posting = findPosting(postingId);
        if (posting.isClosed()) {
            return null;   // 마감 → 알람 없음
        }

        return resolveCurrentStageNames(List.of(posting)).get(posting.getId());
    }

    // 공고별 화면용 [현재 전형]명. 전형 목록은 쿼리 한 번으로 가져오고, currentStage가 없는 공고는 결과에 없다.
    public Map<Long, String> resolveCurrentStageNames(List<Posting> postings) {
        List<Long> previousLookupIds = postings.stream()
                .filter(posting -> posting.getCurrentStage() != null && !isFinalPassConfirmed(posting.getCurrentStage()))
                .map(Posting::getId)
                .toList();
        Map<Long, List<PostingStageFlatProjection>> stagesByPostingId = previousLookupIds.isEmpty()
                ? Map.of()
                : postingStageRepository.findFlatByPostingIds(previousLookupIds).stream()
                        .collect(Collectors.groupingBy(PostingStageFlatProjection::getPostingId));

        Map<Long, String> result = new HashMap<>();
        for (Posting posting : postings) {
            PostingStage current = posting.getCurrentStage();
            if (current == null) {
                continue;
            }
            result.put(posting.getId(), isFinalPassConfirmed(current)
                    ? current.getName()
                    : previousStage(stagesByPostingId.getOrDefault(posting.getId(), List.of()), current)
                            .map(PostingStageFlatProjection::getName)
                            .orElse(current.getName()));
        }
        return result;
    }

    // 화면 [현재 전형]의 순서 (후속 전형 판정용). stages는 그 공고의 전형 목록
    public int resolveCurrentStageOrderIndex(PostingStage current, List<PostingStageFlatProjection> stages) {
        if (isFinalPassConfirmed(current)) {
            return current.getOrderIndex();
        }
        return previousStage(stages, current)
                .map(PostingStageFlatProjection::getOrderIndex)
                .orElse(current.getOrderIndex());
    }

    // 최종합격의 movedAt은 최종합격 승인 시각이라, 기록돼 있으면 최종합격 자신이 확정된 것
    private boolean isFinalPassConfirmed(PostingStage current) {
        return current.getStageType() == StageType.FINAL_PASS && current.getMovedAt() != null;
    }

    // currentStage 바로 앞 순서 전형. 앞 전형이 없으면(첫 전형) empty → 호출부에서 currentStage 자신을 쓴다
    private Optional<PostingStageFlatProjection> previousStage(List<PostingStageFlatProjection> stages,
                                                              PostingStage current) {
        return stages.stream()
                .filter(stage -> stage.getOrderIndex() < current.getOrderIndex())
                .max(Comparator.comparingInt(PostingStageFlatProjection::getOrderIndex));
    }

    private Posting findPosting(Long postingId) {
        return postingRepository.findById(postingId)
                .orElseThrow(() -> new CustomException(PostingErrorCode.POSTING_NOT_FOUND));
    }
}
