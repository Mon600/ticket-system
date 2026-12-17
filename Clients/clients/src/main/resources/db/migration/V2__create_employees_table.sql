CREATE TABLE IF NOT EXISTS employee (
    id UUID PRIMARY KEY,
    first_name VARCHAR(128) NOT NULL,
    last_name VARCHAR(128) NOT NULL,
    email VARCHAR UNIQUE NOT NULL,
    phone_number VARCHAR(25) UNIQUE,
    hashed_password VARCHAR NOT NULL,
    role VARCHAR(32) NOT NULL DEFAULT 'EMPLOYEE',
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT
);