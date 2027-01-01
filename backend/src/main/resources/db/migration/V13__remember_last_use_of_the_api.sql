-- Run manually on Railway Postgres before deploying the backend that counts how many developers use the API.
ALTER TABLE users.developers ADD COLUMN IF NOT EXISTS last_used_on DATE;
