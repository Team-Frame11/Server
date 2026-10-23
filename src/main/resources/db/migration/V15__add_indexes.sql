CREATE INDEX idx_report_comment_report_id ON report_comment (report_id);
CREATE INDEX idx_animals_kind_nm ON animals (kind_nm);
CREATE UNIQUE INDEX uk_rescue_info_number ON rescue_info (number);