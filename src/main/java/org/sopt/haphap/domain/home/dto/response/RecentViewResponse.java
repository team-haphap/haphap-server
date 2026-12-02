package org.sopt.haphap.domain.home.dto.response;

public record RecentViewResponse(
        Long postingId,
        String companyName,
        String title,
        //String position,
        String category,
        String nextStage,    // D-day 칩 대상 전형명 = 현재 전형의 다음 전형 (첫 전형 승인 전엔 첫 전형, 없으면 null)
        String dDayLabel,    // 그 전형 기준 D-day, 마감이면 "마감"
        String logoImageUrl
) {}
