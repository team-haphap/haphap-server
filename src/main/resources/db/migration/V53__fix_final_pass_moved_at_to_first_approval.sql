-- 최종합격 마감 기산점(moved_at)을 "첫" 최종합격 승인 시각으로 고정한다.
-- 이전 코드는 최종합격이 승인될 때마다 moved_at을 다시 찍어서, 승인이 이어지면 마감이 계속 늦춰졌다.
-- 승인된 최종합격이 있는 최종합격 전형은 그 첫 승인 시각(verification_resolved_at)으로 맞춘다.
-- (승인이 없는 최종합격 전형은 V52에서 이미 NULL로 되돌렸다.)
-- 이미 발송된 마감 알림(posting.closed_alram_sent_at)은 건드리지 않는다.

UPDATE posting_stage s
SET moved_at = f.first_approved_at
FROM (
    SELECT r.stage_id, MIN(r.verification_resolved_at) AS first_approved_at
    FROM registration r
    WHERE r.result = 'PASS'
      AND r.verification_status = 'APPROVED'
      AND r.verification_resolved_at IS NOT NULL
    GROUP BY r.stage_id
) f
WHERE s.id = f.stage_id
  AND s.stage_type = 'FINAL_PASS'
  AND s.moved_at IS DISTINCT FROM f.first_approved_at;
