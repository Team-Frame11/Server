ALTER TABLE users
    ADD COLUMN survey_completed_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN survey_expires_at TIMESTAMP WITH TIME ZONE;

-- 마지막 저장 시각을 알 수 없는 기존 완료 회원은 마이그레이션 시점부터 30일간 유지한다.
UPDATE users
SET survey_expires_at = CURRENT_TIMESTAMP + INTERVAL '720 hours'
WHERE is_check = TRUE;
