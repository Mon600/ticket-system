CREATE TABLE IF NOT EXISTS messages (
    id UUID PRIMARY KEY,
    text VARCHAR(1024) NOT NULL,
    user_uuid UUID NOT NULL,
    user_role VARCHAR(32) NOT NULL,
    ticket_id UUID NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL
);