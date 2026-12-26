-- Run manually on Railway Postgres before deploying the backend with access tokens for developers.
CREATE TABLE IF NOT EXISTS users.access_tokens (
    id            UUID         PRIMARY KEY,
    firebase_uid  VARCHAR(128) NOT NULL,
    token_hash    VARCHAR(64)  NOT NULL UNIQUE,
    token_start   VARCHAR(20)  NOT NULL,
    scopes        VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL,
    expires_at    TIMESTAMPTZ  NOT NULL
);

CREATE INDEX IF NOT EXISTS access_tokens_firebase_uid_idx ON users.access_tokens (firebase_uid);
