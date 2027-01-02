package org.sopt.haphap.domain.calendar.dto;

import org.sopt.haphap.domain.posting.domain.AnnouncementLikelihood;

public record CalendarPostingCardResponse (
        Long postingId,
        String companyName,
        String title,
        String categoryName,
        String stageName,
        AnnouncementLikelihood likelihood,
        long participantCount,
        String logoImageUrl
) {
    public static CalendarPostingCardResponse of(
            Long postingId,
            String companyName,
            String title,
            String categoryName,
            String stageName,
            AnnouncementLikelihood likelihood,
            long participantCount,
            String logoImageUrl
    ) {
        return new CalendarPostingCardResponse(
                postingId,
                companyName,
                title,
                categoryName,
                stageName,
                likelihood,
                participantCount,
                logoImageUrl
        );
    }
}