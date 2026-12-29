-- A relation is only between two artists. It was stored again for every song of the joint artist.
-- Run manually on Railway Postgres after deploying the backend that no longer reads TRACK_ID.
BEGIN;
LOCK TABLE ARTIST_RELATION IN ACCESS EXCLUSIVE MODE;

DELETE FROM ARTIST_RELATION repeated USING ARTIST_RELATION kept
WHERE kept.COLLABORATION_ARTIST_ID = repeated.COLLABORATION_ARTIST_ID
  AND kept.MEMBER_ARTIST_ID = repeated.MEMBER_ARTIST_ID
  AND kept._id < repeated._id;

-- This also drops the foreign key, the index and the unique constraint that use the column.
ALTER TABLE ARTIST_RELATION DROP COLUMN TRACK_ID;
ALTER TABLE ARTIST_RELATION ADD UNIQUE (COLLABORATION_ARTIST_ID, MEMBER_ARTIST_ID);

COMMIT;
