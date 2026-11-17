ALTER TABLE medical_prescriptions
    ADD COLUMN previous_prescription_id UUID REFERENCES medical_prescriptions (id) ON DELETE SET NULL;

CREATE UNIQUE INDEX uk_prescription_previous
    ON medical_prescriptions (previous_prescription_id)
    WHERE previous_prescription_id IS NOT NULL;