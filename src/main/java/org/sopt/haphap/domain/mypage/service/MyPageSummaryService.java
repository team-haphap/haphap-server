package org.sopt.haphap.domain.mypage.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.sopt.haphap.domain.mypage.dto.response.MyPageSummaryResponse;
import org.sopt.haphap.domain.posting.repository.PostingStageRepository;
import org.sopt.haphap.domain.registration.domain.RegistrationVerificationStatus;
import org.sopt.haphap.domain.registration.projection.PassCertificationCountProjection;
import org.sopt.haphap.domain.registration.repository.RegistrationRepository;
import org.sopt.haphap.domain.user.entity.User;
import org.sopt.haphap.domain.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MyPageSummaryService {

    private static final int RECENT_PASS_CARD_DAYS = 7;

    private final UserService userService;
    private final RegistrationRepository registrationRepository;
    private final PostingStageRepository postingStageRepository;

    public MyPageSummaryResponse getSummary(Long userId) {
        User user = userService.findById(userId);
        PassCertificationCountProjection counts = registrationRepository.countPassCertifications(userId);

        LocalDateTime since = LocalDateTime.now().minusDays(RECENT_PASS_CARD_DAYS);
        List<Long> recentPassCardIds = registrationRepository.findRecentApprovedPassCardIds(
                userId, RegistrationVerificationStatus.APPROVED, since);

        return MyPageSummaryResponse.of(user, counts,
                hasAnnouncementExpectedThisWeek(LocalDate.now()), recentPassCardIds);
    }

    // 이번 주 = 오늘이 속한 주의 월요일 ~ 일요일 (이미 지난 요일 포함)
    private boolean hasAnnouncementExpectedThisWeek(LocalDate today) {
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        return postingStageRepository.existsByExpectedAnnouncementDateBetween(monday, sunday);
    }
}
