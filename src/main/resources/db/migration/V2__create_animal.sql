CREATE TABLE animals (
    id BIGSERIAL PRIMARY KEY,
    status VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    breed VARCHAR(255) NOT NULL,
    photo_url VARCHAR(255) NOT NULL,
    gender VARCHAR(255) NOT NULL,
    color VARCHAR(255) NOT NULL,
    age INTEGER NOT NULL,
    weight DOUBLE PRECISION NOT NULL,
    neutering BOOLEAN NOT NULL
);

CREATE TABLE health_info (
    animal_id BIGINT PRIMARY KEY,
    heart BOOLEAN NOT NULL,
    parvo BOOLEAN NOT NULL,
    corona BOOLEAN NOT NULL,
    canine BOOLEAN NOT NULL,
    CONSTRAINT fk_health_info_animal
        FOREIGN KEY (animal_id)
        REFERENCES animals (id)
        ON DELETE CASCADE
);

CREATE TABLE rescue_info (
    animal_id BIGINT PRIMARY KEY,
    notice_number VARCHAR(255) NOT NULL,
    location VARCHAR(255) NOT NULL,
    center VARCHAR(255) NOT NULL,
    organ VARCHAR(255) NOT NULL,
    center_number VARCHAR(255) NOT NULL,
    CONSTRAINT fk_rescue_info_animal
        FOREIGN KEY (animal_id)
        REFERENCES animals (id)
        ON DELETE CASCADE
);