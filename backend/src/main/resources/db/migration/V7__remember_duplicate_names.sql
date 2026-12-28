-- The database remembers the other names of songs and artists, so that new charts do not create duplicates again.
-- The old tables were never filled and did not fit the backend. The scripts merge-duplicate-*.sql fill the new ones.
BEGIN;

DROP TABLE DUPLICATE_TRACK;
DROP TABLE DUPLICATE_ARTIST;

CREATE TABLE DUPLICATE_ARTIST (
    DUPLICATE_NAME TEXT PRIMARY KEY,
    ARTIST_ID BIGINT NOT NULL REFERENCES ARTIST(_id)
);
CREATE INDEX idx_duplicate_artist_artist ON DUPLICATE_ARTIST(ARTIST_ID);

-- DUPLICATE_ARTIST_NAME is the name on the chart, which can be the other name of an artist.
CREATE TABLE DUPLICATE_TRACK (
    DUPLICATE_TITLE TEXT NOT NULL,
    DUPLICATE_ARTIST_NAME TEXT NOT NULL,
    TRACK_ID BIGINT NOT NULL REFERENCES TRACK(_id),
    PRIMARY KEY (DUPLICATE_TITLE, DUPLICATE_ARTIST_NAME)
);
CREATE INDEX idx_duplicate_track_track ON DUPLICATE_TRACK(TRACK_ID);

COMMIT;
