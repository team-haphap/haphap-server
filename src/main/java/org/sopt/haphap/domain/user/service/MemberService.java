package org.sopt.haphap.domain.user.service;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.sopt.haphap.domain.registration.domain.RegistrationVerificationStatus;
import org.sopt.haphap.domain.registration.repository.RegistrationRepository;
import org.sopt.haphap.domain.user.dto.MemberAccountResponse;
import org.sopt.haphap.domain.user.dto.MemberResponse;
import org.sopt.haphap.domain.user.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private static final int RECENT_PASS_CARD_DAYS = 7;

    private final UserService userService;
    private final RegistrationRepository registrationRepository;

    public MemberResponse getMyInfo(Long userId) {
        User user = userService.findById(userId);
        List<Long> recentPassCardIds = registrationRepository.findRecentApprovedPassCardIds(
                userId,
                RegistrationVerificationStatus.APPROVED,
                LocalDateTime.now().minusDays(RECENT_PASS_CARD_DAYS));
        return MemberResponse.from(user, recentPassCardIds);
    }

    public MemberAccountResponse getMyAccount(Long userId) {
        return MemberAccountResponse.from(userService.findById(userId));
    }
}