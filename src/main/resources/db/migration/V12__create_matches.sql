CREATE TABLE matches (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    breed VARCHAR(255) NOT NULL,
    gender VARCHAR(255) NOT NULL,
    min_age INTEGER NOT NULL,
    max_age INTEGER NOT NULL,
    min_weight DOUBLE PRECISION NOT NULL,
    max_weight DOUBLE PRECISION NOT NULL,
    CONSTRAINT fk_matches_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
);