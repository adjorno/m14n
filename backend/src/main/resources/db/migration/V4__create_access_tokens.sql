-- Run manually on Railway Postgres before deploying the backend with access tokens for developers.
-- No Flyway — apply with: psql <connection-url> -f V4__create_access_tokens.sql

CREATE TABLE IF NOT EXISTS users.access_tokens (
    firebase_uid  VARCHAR(128) PRIMARY KEY,
    token_hash    VARCHAR(64)  NOT NULL UNIQUE,
    token_start   VARCHAR(20)  NOT NULL,
    scopes        VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL,
    expires_at    TIMESTAMPTZ  NOT NULL
);
