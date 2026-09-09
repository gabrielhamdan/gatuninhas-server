DROP TABLE refresh_tokens;

CREATE TABLE revoked_refresh_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    jti VARCHAR(64) NOT NULL UNIQUE,
    expiry_date TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_revoked_refresh_tokens_expiry_date ON revoked_refresh_tokens (expiry_date);