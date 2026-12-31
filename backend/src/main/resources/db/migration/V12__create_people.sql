-- The people behind the artists: real names, gender, and whether the voice of an artist is female or male.
-- Run manually on Railway Postgres. Nothing reads the tables yet. Filled by scripts/import-people.sql and import-voices.sql.
BEGIN;

-- SOURCE_ID is the id at Wikidata, or else at MusicBrainz.
-- FIRST_NAME, MIDDLE_NAME, LAST_NAME and FULL_NAME are only filled when a source gives them as the real name.
CREATE TABLE PERSON (
    _id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    SOURCE_ID TEXT NOT NULL UNIQUE,
    KNOWN_AS TEXT NOT NULL,
    FIRST_NAME TEXT,
    MIDDLE_NAME TEXT,
    LAST_NAME TEXT,
    FULL_NAME TEXT,
    GENDER TEXT CHECK (GENDER IN ('female', 'male', 'non-binary'))
);
CREATE INDEX idx_person_first_name ON PERSON (lower(FIRST_NAME));

CREATE TABLE ARTIST_PERSON (
    ARTIST_ID BIGINT NOT NULL REFERENCES ARTIST(_id) ON DELETE CASCADE,
    PERSON_ID BIGINT NOT NULL REFERENCES PERSON(_id) ON DELETE CASCADE,
    ROLE TEXT NOT NULL CHECK (ROLE IN ('solo', 'singer', 'member', 'unknown')),
    FIRST_YEAR INT,
    LAST_YEAR INT,
    SOURCE TEXT NOT NULL,
    PRIMARY KEY (ARTIST_ID, PERSON_ID)
);
CREATE INDEX idx_artist_person_person ON ARTIST_PERSON (PERSON_ID);

-- 'varies' means that it depends on the song, for example for producers. No row means unknown.
-- Joint artists have no row: their voices are those of the linked artists.
CREATE TABLE ARTIST_VOICE (
    ARTIST_ID BIGINT PRIMARY KEY REFERENCES ARTIST(_id) ON DELETE CASCADE,
    VOICE TEXT NOT NULL CHECK (VOICE IN ('female', 'male', 'both', 'varies')),
    REVIEWED BOOLEAN NOT NULL
);

COMMIT;
