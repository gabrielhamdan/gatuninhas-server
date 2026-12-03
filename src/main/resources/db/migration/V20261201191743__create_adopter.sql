CREATE TABLE adopter (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    birth_date DATE,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(500) NOT NULL,
    instagram VARCHAR(100),
    cpf VARCHAR(11) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL,
    profession VARCHAR(100)
);