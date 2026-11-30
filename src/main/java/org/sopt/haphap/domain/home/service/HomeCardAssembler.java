package org.sopt.haphap.domain.home.service;

import java.util.List;
import org.sopt.haphap.domain.home.dto.response.RecentViewResponse;
import org.sopt.haphap.domain.posting.domain.Posting;
import org.sopt.haphap.domain.posting.domain.PostingStage;
import org.sopt.haphap.domain.posting.service.support.PostingAggregate;
import org.springframework.stereotype.Component;

/**
 * 홈 화면 공고 카드 공통 조립 로직. [최근 조회한 공고]/[지금 많이 보는 공고]에서 공유.
 * D-day 칩은 공고 리스트와 같은 Posting.resolveDisplay() 기준 — 발표 대기 중인 전형(currentStage),
 * 즉 화면의 [현재 전형] 다음 전형이다 (첫 전형이 승인되기 전에는 첫 전형 자신).
 * 시작 전(currentStage 없음) 공고는 칩을 표시하지 않는다.
 */
@Component
public class HomeCardAssembler {

    public List<RecentViewResponse> assemble(List<Posting> postings, PostingAggregate agg) {
        return postings.stream()
                .map(posting -> assembleOne(posting, agg.companyImageUrl(posting.getId())))
                .toList();
    }

    private RecentViewResponse assembleOne(Posting posting, String logoImageUrl) {
        Posting.StageDisplay display = posting.resolveDisplay();
        PostingStage stage = display.stage();
        String dDayLabel = (display.closed() || stage != null) ? display.label() : null;

        return new RecentViewResponse(
                posting.getId(), posting.getCompany().getName(), posting.getTitle(),
                posting.getCategory().getName(),
                //posting.getPosition(),
                stage == null ? null : stage.getName(), dDayLabel, logoImageUrl);
    }
}
