package org.sopt.haphap.domain.home.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.sopt.haphap.domain.home.dto.response.MyApplicationListResponse;
import org.sopt.haphap.domain.home.dto.response.MyApplicationResponse;
import org.sopt.haphap.domain.posting.domain.CompanyImageType;
import org.sopt.haphap.domain.posting.domain.Posting;
import org.sopt.haphap.domain.posting.service.calculator.CurrentStageResolver;
import org.sopt.haphap.domain.posting.service.support.PostingAggregate;
import org.sopt.haphap.domain.posting.service.support.PostingAggregateLoader;
import org.sopt.haphap.domain.registration.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 홈 [내 지원]: 유저가 결과를 등록한 공고를, 그 공고에 마지막으로 활동한 시각(최근 상태 등록순) 기준
 * 최신순으로 최대 3개까지. 마감된 공고는 제외.
 *
 * 현재 전형(currentStageStatus)은 마지막으로 확정된 전형(CurrentStageResolver), D-day는 그 다음 전형
 * (= 발표 대기 중인 currentStage, 첫 전형이 승인되기 전에는 첫 전형 자신) 기준이다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyApplicationService {

    private static final int MAX_APPLICATIONS = 3;
    private static final String STATUS_SUFFIX = " 발표 중";

    private final RegistrationRepository registrationRepository;
    private final PostingAggregateLoader aggregateLoader;
    private final CurrentStageResolver currentStageResolver;

    public MyApplicationListResponse getMyApplications(Long userId) {
        List<Long> postingIds = registrationRepository.findAppliedPostingIdsOrderByLastActivity(userId);
        if (postingIds.isEmpty()) {
            return MyApplicationListResponse.from(List.of());
        }

        PostingAggregate agg = aggregateLoader.load(postingIds, CompanyImageType.CALENDAR_LOGO);

        List<Posting> postings = postingIds.stream()
                .map(agg::posting)
                .filter(Objects::nonNull)
                .filter(posting -> !posting.isClosed())
                .limit(MAX_APPLICATIONS)
                .toList();
        Map<Long, String> currentStageNames = currentStageResolver.resolveCurrentStageNames(postings);

        List<MyApplicationResponse> result = postings.stream()
                .map(posting -> toResponse(posting, currentStageNames.get(posting.getId()), agg))
                .toList();

        return MyApplicationListResponse.from(result);
    }

    private MyApplicationResponse toResponse(Posting posting, String currentStageName, PostingAggregate agg) {
        return new MyApplicationResponse(
                posting.getId(),
                posting.getCompany().getName(),
                posting.getTitle(),
                //posting.getPosition(),
                posting.getCategory().getName(),
                currentStageName == null ? null : currentStageName + STATUS_SUFFIX,
                resolveDDayLabel(posting),
                agg.companyImageUrl(posting.getId()));
    }

    // 공고 리스트와 같은 D-day 칩 (Posting.resolveDisplay): 발표 대기 중인 전형(currentStage) 기준.
    // 마감 공고는 위에서 걸렀고, 시작 전(currentStage 없음)이면 표시할 게 없다.
    private String resolveDDayLabel(Posting posting) {
        Posting.StageDisplay display = posting.resolveDisplay();
        return display.stage() == null ? null : display.label();
    }
}
