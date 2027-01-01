-- Corrects the artist of one song and, with -v new_title, also its title. Example: a remix was kept as the name of a song.
-- The number of the song stays the same, so charts, trends and links to the song are not touched.
-- The old name is remembered in DUPLICATE_TRACK, so that new charts still find the song.
-- Shows what would change. Changes the database only when it is called with -v apply=yes.
--
--   psql <connection> -v title='Levitating' -v old_artist='...' -v new_artist='Dua Lipa' -f scripts/rename-song.sql
\set ON_ERROR_STOP on
\if :{?apply}
\else
    \set apply no
\endif
\if :{?new_title}
\else
    \set new_title :title
\endif

BEGIN;
LOCK TABLE track, duplicate_track IN SHARE ROW EXCLUSIVE MODE;

CREATE TEMP TABLE rename ON COMMIT DROP AS
SELECT track._id AS track_id, track.title AS old_title, :'new_title' AS title, old.name AS old_artist, new._id AS artist_id, new.name AS new_artist
FROM track
JOIN artist old ON old._id = track.artist_id
JOIN artist new ON new.name = :'new_artist'
WHERE track.title = :'title' AND old.name = :'old_artist' AND (old._id, track.title) <> (new._id, :'new_title');

DO $$
BEGIN
    IF (SELECT count(*) FROM rename) <> 1 THEN
        RAISE EXCEPTION 'Found no song or more than one. Check the title and both artists.';
    END IF;
    IF EXISTS (SELECT FROM track JOIN rename USING (title, artist_id)) THEN
        RAISE EXCEPTION 'The new artist already has a song with this title. Merge the two songs instead.';
    END IF;
END $$;

SELECT old_title, old_artist, title AS new_title, new_artist,
       (SELECT count(*) FROM chart_track WHERE chart_track.track_id = rename.track_id) AS positions
FROM rename;

UPDATE track SET title = rename.title, artist_id = rename.artist_id, artist_name = new_artist FROM rename WHERE _id = track_id;

DELETE FROM duplicate_track USING rename
WHERE (duplicate_title, duplicate_artist_name) = (title, new_artist);
INSERT INTO duplicate_track (duplicate_title, duplicate_artist_name, track_id)
SELECT old_title, old_artist, track_id FROM rename
ON CONFLICT (duplicate_title, duplicate_artist_name) DO UPDATE SET track_id = excluded.track_id;

\if :apply
    SELECT refresh_global_rankings();
    COMMIT;
    \echo Saved.
\else
    ROLLBACK;
    \echo Nothing was saved. Add -v apply=yes to save the changes.
\endif
