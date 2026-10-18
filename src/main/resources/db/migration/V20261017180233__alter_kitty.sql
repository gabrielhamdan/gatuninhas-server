ALTER TABLE kitties
ADD COLUMN clinical_history_id UUID UNIQUE
REFERENCES kitty_clinical_histories(id);