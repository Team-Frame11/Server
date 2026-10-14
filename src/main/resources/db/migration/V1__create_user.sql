CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    gender VARCHAR(255) NOT NULL,
    birth DATE
);

CREATE TABLE user_details (
    user_id BIGINT PRIMARY KEY,
    living_space VARCHAR(255) NOT NULL,
    absence INTEGER NOT NULL,
    has_child BOOLEAN NOT NULL,
    housemate_count INTEGER NOT NULL,
    pet_count INTEGER NOT NULL,
    experience_years INTEGER NOT NULL,
    has_allergy BOOLEAN NOT NULL,
    CONSTRAINT fk_user_details_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
);