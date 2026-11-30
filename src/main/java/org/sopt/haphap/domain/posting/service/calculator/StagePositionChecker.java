package org.sopt.haphap.domain.posting.service.calculator;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.sopt.haphap.domain.posting.domain.Posting;
import org.sopt.haphap.domain.posting.domain.PostingStage;
import org.sopt.haphap.domain.posting.dto.projection.PostingStageFlatProjection;
import org.sopt.haphap.domain.posting.repository.PostingRepository;
import org.sopt.haphap.domain.posting.repository.PostingStageRepository;
import org.springframework.stereotype.Component;

// 어떤 전형이 화면의 [현재 전형](CurrentStageResolver) 기준으로 "후속 전형"(다음 전형보다도 더 뒤)인지 판단.
// 예) 서류만 승인됨(현재 서류, 다음 1차 면접) → 2차 면접·최종합격이 후속.
@Component
@RequiredArgsConstructor
public class StagePositionChecker {

    private final PostingRepository postingRepository;
    private final PostingStageRepository postingStageRepository;
    private final CurrentStageResolver currentStageResolver;

    public boolean isSubsequentStage(Long postingId, Long stageId) {
        Posting posting = postingRepository.findById(postingId)
                .orElseThrow(() -> new IllegalStateException("존재하지 않는 공고입니다: " + postingId));
        PostingStage current = posting.getCurrentStage();
        if (current == null) {
            return false;   // currentStage 미초기화 상태면 후속 여부를 판단할 기준이 없음
        }
        List<PostingStageFlatProjection> stages = postingStageRepository.findFlatByPostingIds(List.of(postingId));
        PostingStageFlatProjection target = stages.stream()
                .filter(stage -> stage.getStageId().equals(stageId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("공고에 없는 전형입니다: " + stageId));

        // 현재 전형과 대상 전형 사이에 다른 전형(= 다음 전형)이 끼어 있으면 후속
        int currentOrder = currentStageResolver.resolveCurrentStageOrderIndex(current, stages);
        return stages.stream()
                .anyMatch(stage -> stage.getOrderIndex() > currentOrder
                        && stage.getOrderIndex() < target.getOrderIndex());
    }
}
