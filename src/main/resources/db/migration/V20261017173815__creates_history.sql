CREATE TABLE kitty_clinical_histories (
    id UUID PRIMARY KEY,
    kitty_id UUID NOT NULL UNIQUE REFERENCES kitties(id),
    respiratory BOOLEAN,
    ocular BOOLEAN,
    vomiting BOOLEAN,
    diarrhea BOOLEAN
);

CREATE TABLE medical_treatments (
    id UUID PRIMARY KEY,
    description TEXT NOT NULL,
    start_date DATE,
    end_date DATE,
    clinical_history_id UUID NOT NULL
        REFERENCES kitty_clinical_histories(id)
);

CREATE TABLE medical_conditions (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    type VARCHAR(255) NOT NULL,
    clinical_history_id UUID NOT NULL
        REFERENCES kitty_clinical_histories(id)
);

CREATE TABLE test_types (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE medical_tests (
    id UUID PRIMARY KEY,
    test_date DATE NOT NULL,
    proof_document_path VARCHAR(1024),
    clinical_history_id UUID NOT NULL
        REFERENCES kitty_clinical_histories(id),
    test_type_id UUID NOT NULL REFERENCES test_types(id)
);