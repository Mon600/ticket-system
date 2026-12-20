CREATE TABLE IF NOT EXISTS tickets (
    id UUID PRIMARY KEY,
    title VARCHAR(128) NOT NULL,
    client_uuid UUID NOT NULL,
    employee_uuid UUID DEFAULT NULL,
    cause VARCHAR(32) NOT NULL DEFAULT 'ACCOUNT',
    is_closed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_client_uuid ON tickets(client_uuid);
CREATE INDEX IF NOT EXISTS idx_employee_uuid ON tickets(employee_uuid);
CREATE INDEX IF NOT EXISTS idx_cause ON tickets(cause);