CREATE TABLE medication_types (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE medications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    laboratory VARCHAR(255) NOT NULL,
    medication_type_id UUID NOT NULL REFERENCES medication_types (id),
    CONSTRAINT uk_medications_name_laboratory UNIQUE (name, laboratory)
);

CREATE TABLE medical_prescriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    clinical_history_id UUID NOT NULL REFERENCES kitty_clinical_histories (id),
    medication_id UUID NOT NULL REFERENCES medications (id),
    regimen VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    dose VARCHAR(255),
    frequency VARCHAR(255),
    batch VARCHAR(100)
);