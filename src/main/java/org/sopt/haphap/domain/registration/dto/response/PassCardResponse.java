package org.sopt.haphap.domain.registration.dto.response;

import java.time.LocalDateTime;
import org.sopt.haphap.domain.posting.domain.Category;
import org.sopt.haphap.domain.posting.domain.Posting;
import org.sopt.haphap.domain.registration.domain.Registration;
import org.sopt.haphap.domain.user.entity.User;

public record PassCardResponse(
        Long registrationId,
        String userName,
        String companyName,
        String companyCardLogoImageUrl,
        String title,
        String cardImageUrl,
        boolean confirmed,
        Long stageId,
        String stageName,
        int orderIndex,
        LocalDateTime approvedAt
) {
    public static PassCardResponse from(Registration registration) {
        Posting posting = registration.getPosting();
        Category category = posting.getCategory();
        return new PassCardResponse(
                registration.getId(),
                displayName(registration.getUser()),
                posting.getCompany().getName(),
                posting.getCompany().getCardLogoImageUrl(),
                posting.getTitle(),
                category.getCardImageUrl(),
                registration.isPassCardConfirmed(),
                registration.getStage().getId(),
                registration.getStage().getName(),
                registration.getStage().getOrderIndex(),
                registration.getVerificationResolvedAt()
        );
    }

    // 이름이 없거나 애플 기본값이면 닉네임("익명의 OOO")으로 대체
    private static String displayName(User user) {
        String name = user.getName();
        if (name == null || name.isBlank() || User.DEFAULT_APPLE_NAME.equals(name)) {
            return user.getAnonymousName();
        }
        return name;
    }
}
