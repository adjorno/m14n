-- Run manually on Railway Postgres before deploying the backend with access tokens for developers.
CREATE TABLE IF NOT EXISTS users.access_tokens (
    firebase_uid  VARCHAR(128) PRIMARY KEY,
    token_hash    VARCHAR(64)  NOT NULL UNIQUE,
    token_start   VARCHAR(20)  NOT NULL,
    scopes        VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL,
    expires_at    TIMESTAMPTZ  NOT NULL
);
