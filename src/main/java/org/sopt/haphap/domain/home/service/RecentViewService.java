package org.sopt.haphap.domain.home.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.sopt.haphap.domain.home.dto.response.RecentViewListResponse;
import org.sopt.haphap.domain.home.repository.PostingViewHistoryRepository;
import org.sopt.haphap.domain.posting.domain.CompanyImageType;
import org.sopt.haphap.domain.posting.domain.Posting;
import org.sopt.haphap.domain.posting.service.support.PostingAggregate;
import org.sopt.haphap.domain.posting.service.support.PostingAggregateLoader;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 홈 [최근 조회한 공고]: 최대 10개, 30일 이내 조회분만, 마감된 공고도 노출.
 * D-day는 [내 지원]·공고 리스트와 같은 규칙(HomeCardAssembler) — 현재 전형의 다음 전형 기준.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecentViewService {

    private static final int MAX_RECENT_VIEWS = 10;
    private static final int RETENTION_DAYS = 30;

    private final PostingViewHistoryRepository postingViewHistoryRepository;
    private final PostingAggregateLoader aggregateLoader;
    private final HomeCardAssembler homeCardAssembler;

    public RecentViewListResponse getRecentViews(Long userId) {
        LocalDateTime since = LocalDateTime.now().minusDays(RETENTION_DAYS);
        List<Long> postingIds = postingViewHistoryRepository
                .findRecentPostingIds(userId, since, PageRequest.of(0, MAX_RECENT_VIEWS));
        if (postingIds.isEmpty()) {
            return RecentViewListResponse.from(List.of());
        }

        PostingAggregate agg = aggregateLoader.load(postingIds, CompanyImageType.POPULAR);

        List<Posting> postings = postingIds.stream()
                .map(agg::posting)
                .filter(Objects::nonNull)
                .toList();

        return RecentViewListResponse.from(homeCardAssembler.assemble(postings, agg));
    }
}
