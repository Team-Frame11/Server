ALTER TABLE users
    ADD COLUMN username VARCHAR(255),
    ADD COLUMN name VARCHAR(255),
    ADD COLUMN birth DATE;

-- Existing users did not provide a username; their unique email is a temporary value.
UPDATE users
SET username = email
WHERE username IS NULL;

ALTER TABLE users
    ALTER COLUMN username SET NOT NULL,
    ADD CONSTRAINT users_username_unique UNIQUE (username);
