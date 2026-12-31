package org.sopt.haphap.domain.user.entity;

import jakarta.persistence.*;
import lombok.*;
import org.sopt.haphap.global.code.GlobalErrorCode;
import org.sopt.haphap.global.common.BaseEntity;
import org.sopt.haphap.global.crypto.AppleRefreshTokenConverter;
import org.sopt.haphap.global.exception.CustomException;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"provider", "provider_id"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor

public class User extends BaseEntity {

    private static final String WITHDRAWN_DISPLAY_NAME = "탈퇴한 사용자";
    public static final String DEFAULT_APPLE_NAME = "애플 사용자";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String anonymousName;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    private LocalDate birthDate;

    private String gender;

    private String ageRange;

    private String phoneNumber;

    private String profileImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Provider provider;

    @Column(nullable = false)
    private String providerId;

    //DB에 AES-GCM 암호문으로 자격 증명 저장하기
    @Convert(converter = AppleRefreshTokenConverter.class)
    @Column(length = 512)
    private String appleRefreshToken;

    // 회원 탈퇴

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WithdrawalStatus withdrawalStatus = WithdrawalStatus.ACTIVE;

    private LocalDateTime withdrawalRequestedAt;

    @Builder.Default
    @Column(nullable = false)
    private int withdrawalRetryCount = 0;

    private LocalDateTime withdrawnAt;

    // 프로필 수정: null인 항목은 그대로 둔다
    public void updateProfile(String anonymousName, String profileImageUrl) {
        if (anonymousName != null) {
            this.anonymousName = anonymousName;
        }
        if (profileImageUrl != null) {
            this.profileImageUrl = profileImageUrl;
        }
    }

    public void updateAppleRefreshToken(String refreshToken) {
        this.appleRefreshToken = refreshToken;
    }

    public boolean isActive() {
        return this.withdrawalStatus == WithdrawalStatus.ACTIVE;
    }

    public boolean isWithdrawn() {
        return this.withdrawalStatus == WithdrawalStatus.WITHDRAWN;
    }

    @Builder.Default
    @Column(name = "point_balance", nullable = false)
    private int pointBalance = 0;

    /** 1단계: 개인정보 즉시 파기. 외부 연동 해제에 필요한 providerId·appleRefreshToken만 남기기 */
    public void startWithdrawal() {
        if (!isActive()) {
            throw new CustomException(GlobalErrorCode.USER_NOT_FOUND);
        }
        this.name = WITHDRAWN_DISPLAY_NAME;
        this.email = "withdrawn+" + UUID.randomUUID() + "@deleted.local";
        this.anonymousName = "탈퇴한 사용자";
        this.pointBalance=0;
        this.birthDate = null;
        this.gender = null;
        this.ageRange = null;
        this.phoneNumber = null;
        this.withdrawalRequestedAt = LocalDateTime.now();
        this.withdrawalRetryCount = 0;

        if (this.provider == Provider.LOCAL) {   // [리뷰 B]
            markWithdrawn();
            return;
        }
        this.withdrawalStatus = WithdrawalStatus.PENDING_UNLINK;
    }

    /** 2단계: 외부 연동 해제 성공 후 식별정보까지 파기. 여러 번 불려도 결과가 같도록 */
    public void completeWithdrawal() {
        if (this.withdrawalStatus != WithdrawalStatus.PENDING_UNLINK) {
            return;
        }
        markWithdrawn();
    }

    /** 연동 해제 실패 기록. 최대 횟수에 도달하면 종료 상태로 */
    public boolean recordUnlinkFailure(int maxRetry) {
        if (this.withdrawalStatus != WithdrawalStatus.PENDING_UNLINK) {
            return false;   // 이미 완료/종료됨 → 카운트도 알림도 없음
        }
        this.withdrawalRetryCount++;
        if (this.withdrawalRetryCount >= maxRetry) {
            this.withdrawalStatus = WithdrawalStatus.UNLINK_FAILED;
            return true;   // "이번에 종료 상태가 됐다" → 운영 알림은 이때 한 번만
        }
        return false;
    }

    // 관리자 수동 복구 : Unlink_failed 에서 Pending_unlink로..
    public void resetUnlinkRetry() {
        if (this.withdrawalStatus != WithdrawalStatus.UNLINK_FAILED) {
            return;
        }
        this.withdrawalStatus = WithdrawalStatus.PENDING_UNLINK;
        this.withdrawalRetryCount = 0;
    }

    private void markWithdrawn() {
        this.providerId = "WITHDRAWN_" + UUID.randomUUID();   // 원래 ID와 연결 불가능한 값
        this.appleRefreshToken = null;
        this.withdrawalStatus = WithdrawalStatus.WITHDRAWN;
        this.withdrawnAt = LocalDateTime.now();
    }
}