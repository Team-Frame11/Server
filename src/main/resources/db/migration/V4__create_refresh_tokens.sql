CREATE TABLE refresh_tokens
(
    jti         VARCHAR(36) PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users(id),
    expires_at  TIMESTAMP WITH TIME ZONE NOT NULL
);