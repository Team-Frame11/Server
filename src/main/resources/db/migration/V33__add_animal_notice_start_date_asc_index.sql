CREATE INDEX idx_animals_notice_start_date_asc_id
ON animals (notice_start_date ASC NULLS LAST, id ASC);
