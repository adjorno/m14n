-- Run manually on Railway Postgres before deploying the backend that asks developers to accept the terms.
CREATE TABLE IF NOT EXISTS users.developers (
    firebase_uid      VARCHAR(128) PRIMARY KEY,
    terms_version     VARCHAR(20)  NOT NULL,
    terms_accepted_at TIMESTAMPTZ  NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL
);
