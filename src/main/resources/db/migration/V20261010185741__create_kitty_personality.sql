CREATE TABLE kitty_personality (
    id         UUID PRIMARY KEY,
    kitty_id   UUID NOT NULL UNIQUE REFERENCES kitties(id) ON DELETE CASCADE,
    affection  INT NOT NULL DEFAULT 3 CHECK (affection BETWEEN 1 AND 5),
    energy     INT NOT NULL DEFAULT 3 CHECK (energy BETWEEN 1 AND 5),
    curiosity  INT NOT NULL DEFAULT 3 CHECK (curiosity BETWEEN 1 AND 5),
    shyness    INT NOT NULL DEFAULT 3 CHECK (shyness BETWEEN 1 AND 5),
    sleepiness INT NOT NULL DEFAULT 3 CHECK (sleepiness BETWEEN 1 AND 5),
    fear       INT NOT NULL DEFAULT 3 CHECK (fear BETWEEN 1 AND 5)
);