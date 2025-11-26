ALTER TABLE user_table
ALTER COLUMN birth_date TYPE DATE
USING birth_date::date,

ALTER COLUMN birth_date SET NOT NULL;