CREATE TABLE adoptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    kitty_id UUID NOT NULL REFERENCES kitties (id),
    adopter_id UUID NOT NULL REFERENCES adopter (id),
    adoption_date DATE NOT NULL,
    return_date DATE,
    return_reason TEXT
);

CREATE UNIQUE INDEX uk_adoptions_active_kitty ON adoptions (kitty_id) WHERE return_date IS NULL;

CREATE INDEX idx_adoptions_adopter ON adoptions (adopter_id);