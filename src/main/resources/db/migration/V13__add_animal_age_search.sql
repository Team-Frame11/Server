-- Keep the crawled age string unchanged. Numeric filters use explicit years of
-- age, or an approximate year difference for the provider's YYYY(년생) format.
-- Unknown/ambiguous text is NULL and does not match numeric age filters.
CREATE FUNCTION itda_animal_age(raw_age TEXT) RETURNS INTEGER
LANGUAGE plpgsql STABLE AS $$
DECLARE
    value TEXT := btrim(raw_age);
    birth_year INTEGER;
    this_year INTEGER := EXTRACT(YEAR FROM CURRENT_DATE)::INTEGER;
BEGIN
    IF value ~ '^[0-9]{1,2}(세)?$' THEN
        RETURN regexp_replace(value, '세$', '')::INTEGER;
    ELSIF value ~ '^[0-9]{4}[[:space:]]*\(년생\)$' THEN
        birth_year := substring(value FROM 1 FOR 4)::INTEGER;
        IF birth_year BETWEEN this_year - 99 AND this_year THEN
            RETURN this_year - birth_year;
        END IF;
    END IF;
    RETURN NULL;
END;
$$;
