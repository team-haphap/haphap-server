package org.sopt.haphap.domain.user.dto;

import java.util.List;
import org.sopt.haphap.domain.user.entity.User;
import org.sopt.haphap.domain.user.entity.Provider;

public record MemberResponse(
        String name,
        String anonymousName,
        String email,
        String profileImageUrl,
        int pointBalance,
        Provider provider,
        List<Long> recentPassCardIds
) {
    public static MemberResponse from(User user, List<Long> recentPassCardIds) {
        return new MemberResponse(
                user.getName(),
                user.getAnonymousName(),
                user.getEmail(),
                user.getProfileImageUrl(),
                user.getPointBalance(),
                user.getProvider(),
                recentPassCardIds
        );
    }
}