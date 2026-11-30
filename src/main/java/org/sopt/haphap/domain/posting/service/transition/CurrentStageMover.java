package org.sopt.haphap.domain.posting.service.transition;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.sopt.haphap.domain.posting.domain.Posting;
import org.sopt.haphap.domain.posting.domain.PostingStage;
import org.sopt.haphap.domain.posting.domain.StageType;
import org.sopt.haphap.domain.registration.repository.RegistrationRepository;
import org.springframework.stereotype.Component;

/**
 * 현재 전형 포인터 이동의 공통 규칙 (자동 이동 · 운영진 수동 이동 · 첫 전형 초기화).
 *
 * 최종합격(FINAL_PASS)의 movedAt은 "도착 시각"이 아니라 "최종합격 승인 시각"이다 — Posting.isClosed()가
 * 이 시각 + 4일로 마감을 판단하므로, 도착만으로 찍으면 최종합격 승인이 없어도 4일 뒤 마감돼버린다.
 * 그래서 도착 시점엔 이미 승인된 최종합격이 있으면 그 마지막 승인 시각, 없으면 비워 두고
 * 이후 승인은 StageTransitionAdvancer가 찍는다.
 */
@Component
@RequiredArgsConstructor
public class CurrentStageMover {

    private final RegistrationRepository registrationRepository;

    public void moveTo(Posting posting, PostingStage stage) {
        stage.markMoved(stage.getStageType() == StageType.FINAL_PASS
                ? registrationRepository.findLatestApprovedPassResolvedAt(posting.getId(), stage.getId())
                : LocalDateTime.now());
        posting.moveCurrentStageTo(stage);
    }
}
