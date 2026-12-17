CREATE TABLE IF NOT EXISTS  refresh_token (
    id UUID PRIMARY KEY,
    token_hash VARCHAR NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    user_uuid UUID NOT NULL,
    user_role VARCHAR(32) NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT
);

CREATE INDEX IF NOT EXISTS idx_user_id ON refresh_token(user_uuid);
CREATE INDEX IF NOT EXISTS idx_hash_and_revoked ON refresh_token(token_hash, revoked);