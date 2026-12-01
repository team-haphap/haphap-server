package org.sopt.haphap.domain.passcard.dto.response;

import java.time.LocalDateTime;
import org.sopt.haphap.domain.registration.domain.Registration;

public record PassCardArchiveItemResponse(
        Long registrationId,
        String companyName,
        String companyLogoImageUrl,
        String title,
        String category,
        LocalDateTime confirmedAt
) {
    public static PassCardArchiveItemResponse from(Registration registration, String calendarLogoUrl) {
        return new PassCardArchiveItemResponse(
                registration.getId(),
                registration.getPosting().getCompany().getName(),
                calendarLogoUrl,
                registration.getPosting().getTitle(),
                registration.getPosting().getCategory().getName(),
                registration.getPassCardConfirmedAt()
        );
    }
}
