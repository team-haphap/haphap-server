-- 최종합격 전형의 moved_at은 "최종합격 승인 시각"(Posting.isClosed()의 +4일 마감 기산점)이다.
-- 이전 코드는 최종합격에 도착(직전 전형 승인 · 운영진 수동 이동)만 해도 moved_at을 찍어서,
-- 최종합격 승인이 하나도 없는데 도착 4일 뒤 마감되는 공고가 생겼다.
-- 승인된 최종합격이 없는 최종합격 전형의 moved_at을 비워 마감 카운트를 승인 전 상태로 되돌린다.
-- 승인된 최종합격이 있는 전형은 승인 시점에 이미 다시 찍혔으므로 건드리지 않는다.
-- 이미 발송된 마감 알림(posting.closed_alram_sent_at)은 되돌리지 않는다.

UPDATE posting_stage s
SET moved_at = NULL
WHERE s.stage_type = 'FINAL_PASS'
  AND s.moved_at IS NOT NULL
  AND NOT EXISTS (
      SELECT 1
      FROM registration r
      WHERE r.stage_id = s.id
        AND r.result = 'PASS'
        AND r.verification_status = 'APPROVED'
  );
