ALTER TABLE animals ADD COLUMN notice_start_date DATE;

CREATE INDEX idx_animals_notice_start_date_id
ON animals (notice_start_date DESC NULLS LAST, id DESC);
