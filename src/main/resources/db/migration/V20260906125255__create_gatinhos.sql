CREATE TABLE kitty_image (
    id UUID PRIMARY KEY,
    ext VARCHAR(255) NOT NULL,
    kitty_id UUID NOT NULL
);

CREATE TABLE kitties (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    sex VARCHAR(20),
    profile_image_id UUID,
    intake_notes TEXT,
    temperament TEXT,
    CONSTRAINT fk_kitties_profile_image
        FOREIGN KEY (profile_image_id)
        REFERENCES kitty_image (id)
);

ALTER TABLE kitty_image
    ADD CONSTRAINT fk_kitty_image_kitty
    FOREIGN KEY (kitty_id)
    REFERENCES kitties (id);