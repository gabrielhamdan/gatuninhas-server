ALTER TABLE kitties ADD COLUMN coat_id BIGINT;
ALTER TABLE kitties ADD CONSTRAINT fk_kitty_coat FOREIGN KEY (coat_id) REFERENCES kitty_coat(id);