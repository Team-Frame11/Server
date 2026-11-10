ALTER TABLE users ADD COLUMN is_check BOOLEAN NOT NULL DEFAULT FALSE;

-- 이미 추천 결과가 저장된 회원은 검사를 완료한 것으로 반영한다.
UPDATE users u
SET is_check = TRUE
WHERE EXISTS (SELECT 1 FROM matches m WHERE m.user_id = u.id);
