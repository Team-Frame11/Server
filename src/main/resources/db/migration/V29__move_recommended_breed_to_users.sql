ALTER TABLE users ADD COLUMN recommended_breed VARCHAR(255);

UPDATE users AS u
SET recommended_breed = m.breed
FROM matches AS m
WHERE m.user_id = u.id;

DROP TABLE matches;
