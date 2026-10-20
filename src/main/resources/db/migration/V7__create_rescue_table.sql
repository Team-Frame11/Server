CREATE TABLE rescue_info(
    id BIGSERIAL PRIMARY KEY ,
    number VARCHAR(50) NOT NULL ,
    location VARCHAR(50) NOT NULL ,
    center VARCHAR(50) NOT NULL,
    organ VARCHAR(50) NOT NULL,
    centernumber VARCHAR(50) NOT NULL
)