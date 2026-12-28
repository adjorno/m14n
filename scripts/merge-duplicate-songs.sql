-- Merges the approved duplicates from duplicates/songs.tsv (adjorno/billibdata) into one song each.
-- The chart history and the links to artists move to the song that is kept. Running it again changes nothing.
-- The other names are remembered in DUPLICATE_TRACK, so that new charts do not create the duplicates again.
-- Shows what would change. Changes the database only when it is called with -v apply=yes.
--
--   psql <connection> -f scripts/merge-duplicate-songs.sql < duplicates/songs.tsv
\set ON_ERROR_STOP on
\if :{?apply}
\else
    \set apply no
\endif

BEGIN;
LOCK TABLE track, chart_track, duplicate_track IN SHARE ROW EXCLUSIVE MODE;

CREATE TEMP TABLE duplicate (
    title TEXT NOT NULL,
    artist TEXT NOT NULL,
    duplicate_title TEXT NOT NULL,
    duplicate_artist TEXT NOT NULL,
    source TEXT NOT NULL,
    decision TEXT NOT NULL CHECK (decision IN ('approved', 'rejected')),
    PRIMARY KEY (duplicate_title, duplicate_artist)
) ON COMMIT DROP;
-- Names contain quotation marks, so a character that never occurs is used for quoting.
-- The database contains songs with an empty artist name.
\copy duplicate FROM pstdin WITH (FORMAT csv, DELIMITER E'\t', QUOTE E'\b', HEADER MATCH, FORCE_NOT_NULL (artist, duplicate_artist))

DELETE FROM duplicate_track USING duplicate
WHERE decision = 'rejected'
  AND (duplicate_track.duplicate_title, duplicate_artist_name) = (duplicate.duplicate_title, duplicate_artist);
DELETE FROM duplicate WHERE decision = 'rejected';

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM duplicate) THEN
        RAISE EXCEPTION 'The list contains no approved duplicates.';
    END IF;
    IF EXISTS (
        SELECT FROM duplicate kept
        JOIN duplicate removed ON (kept.title, kept.artist) = (removed.duplicate_title, removed.duplicate_artist)
    ) THEN
        RAISE EXCEPTION 'A song is listed as the name to keep and as a duplicate.';
    END IF;
END $$;

-- The list has the names from the charts, and some of these artists were merged into another one later.
-- A new chart can bring such a name back as a second artist.
CREATE TEMP TABLE artist_name ON COMMIT DROP AS
SELECT name, _id AS artist_id, FALSE AS merged FROM artist
UNION ALL SELECT duplicate_name, artist_id, TRUE FROM duplicate_artist;
CREATE INDEX ON artist_name (name);
ANALYZE artist_name;

CREATE TEMP TABLE remembered ON COMMIT DROP AS
SELECT DISTINCT ON (duplicate_title, duplicate_artist)
       duplicate_title, duplicate_artist, track._id AS track_id, track.artist_id
FROM duplicate
JOIN artist_name ON name = duplicate.artist
JOIN track ON track.artist_id = artist_name.artist_id AND track.title = duplicate.title
ORDER BY duplicate_title, duplicate_artist, merged DESC;

CREATE TEMP TABLE merge ON COMMIT DROP AS
SELECT DISTINCT removed._id AS removed_id, remembered.track_id AS kept_id, remembered.artist_id AS kept_artist_id
FROM remembered
JOIN artist_name ON name = duplicate_artist
JOIN track removed ON removed.artist_id = artist_name.artist_id AND removed.title = duplicate_title
WHERE removed._id <> remembered.track_id;
CREATE UNIQUE INDEX ON merge (removed_id);

CREATE TEMP TABLE song ON COMMIT DROP AS
SELECT removed_id AS track_id, kept_id FROM merge UNION SELECT kept_id, kept_id FROM merge;
ANALYZE merge;
ANALYZE song;

DO $$
BEGIN
    IF EXISTS (
        SELECT FROM chart_track JOIN song USING (track_id)
        GROUP BY chart_list_id, kept_id HAVING count(*) > 1
    ) THEN
        RAISE EXCEPTION 'Two names of a song are on the same chart in the same week, so they are different songs.';
    END IF;
END $$;

SELECT (SELECT count(*) FROM duplicate) AS listed,
       (SELECT count(*) FROM remembered) AS remembered,
       (SELECT count(*) FROM merge) AS duplicates_to_merge,
       (SELECT count(DISTINCT kept_id) FROM merge) AS songs_kept,
       (SELECT count(*) FROM chart_track WHERE track_id IN (SELECT removed_id FROM merge)) AS positions_moved;

UPDATE chart_track SET track_id = kept_id FROM merge WHERE track_id = removed_id;
UPDATE chart_track_position SET track_id = kept_id FROM merge WHERE track_id = removed_id;

INSERT INTO artist_relation (collaboration_artist_id, member_artist_id, track_id)
SELECT DISTINCT kept_artist_id, member_artist_id, kept_id
FROM merge JOIN artist_relation removed ON removed.track_id = removed_id
WHERE member_artist_id <> kept_artist_id
  AND NOT EXISTS (
      SELECT FROM artist_relation known
      WHERE known.track_id = kept_id AND known.member_artist_id = removed.member_artist_id
  );
DELETE FROM artist_relation USING merge WHERE track_id = removed_id;

UPDATE day_track SET track_id = kept_id FROM merge WHERE track_id = removed_id;

-- Both names of a song can be listed in the same week.
DELETE FROM trend_track USING (
    SELECT _id, row_number() OVER (
        PARTITION BY trend_type_id, week_id, coalesce(kept_id, track_id) ORDER BY removed_id NULLS FIRST
    ) AS copy
    FROM trend_track LEFT JOIN merge ON track_id = removed_id
) listed
WHERE trend_track._id = listed._id AND copy > 1;
UPDATE trend_track SET track_id = kept_id FROM merge WHERE track_id = removed_id;

UPDATE duplicate_track SET track_id = kept_id FROM merge WHERE track_id = removed_id;
INSERT INTO duplicate_track (duplicate_title, duplicate_artist_name, track_id)
SELECT duplicate_title, duplicate_artist, track_id FROM remembered
ON CONFLICT (duplicate_title, duplicate_artist_name) DO UPDATE SET track_id = excluded.track_id;

DELETE FROM track USING merge WHERE _id = removed_id;

\if :apply
    SELECT refresh_global_rankings();
    COMMIT;
    \echo Saved.
\else
    ROLLBACK;
    \echo Nothing was saved. Add -v apply=yes to save the changes.
\endif
