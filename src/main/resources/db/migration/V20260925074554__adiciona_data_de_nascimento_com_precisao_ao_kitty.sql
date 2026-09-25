ALTER TABLE kitties
    ADD COLUMN birth_date_precision VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN',
    ADD COLUMN birth_date DATE;

ALTER TABLE kitties
    ALTER COLUMN birth_date_precision DROP DEFAULT;