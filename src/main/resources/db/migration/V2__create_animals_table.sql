CREATE TABLE animals(
    id BIGSERIAL PRIMARY KEY,
    photourl VARCHAR(255) NOT NULL,
    gender VARCHAR(10) NOT NULL,
    breed VARCHAR(100) NOT NULL ,
    color VARCHAR(50) NOT NULL ,
    age VARCHAR(50) not null ,
    weight FLOAT NOT NULL ,
    neutering BOOLEAN NOT NULL,
    kindNm VARCHAR(50) NOT NULL,
    upKindNm VARCHAR(10) NOT NULL,
    rescue_info_id BIGINT NOT NULL UNIQUE REFERENCES rescue_info(id)
)