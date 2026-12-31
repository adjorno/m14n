-- Sets the voice of artists from a file, or updates it. A calculated voice never replaces a reviewed one.
-- A row is skipped when the id and the name of the artist do not fit together.
-- Shows what would change. Changes the database only when it is called with -v apply=yes.
--
--   psql <connection> -f scripts/import-voices.sql < voices.tsv
\set ON_ERROR_STOP on
\if :{?apply}
\else
    \set apply no
\endif

BEGIN;

CREATE TEMP TABLE entry (artist_id BIGINT PRIMARY KEY, artist_name TEXT, voice TEXT, reviewed BOOLEAN) ON COMMIT DROP;
-- Names contain quotation marks, so a character that never occurs is used for quoting.
\copy entry FROM pstdin WITH (FORMAT csv, DELIMITER E'\t', QUOTE E'\b', HEADER MATCH)

\echo Skipped, because the artist has another name or does not exist (at most 20 are shown):
SELECT entry.*, artist.name AS name_in_database
FROM entry LEFT JOIN artist ON artist._id = entry.artist_id
WHERE artist.name IS DISTINCT FROM entry.artist_name
ORDER BY 1 LIMIT 20;

INSERT INTO artist_voice AS known (artist_id, voice, reviewed)
SELECT artist_id, voice, reviewed
FROM entry JOIN artist ON artist._id = artist_id AND artist.name = artist_name
ON CONFLICT (artist_id) DO UPDATE SET voice = excluded.voice, reviewed = excluded.reviewed
WHERE excluded.reviewed OR NOT known.reviewed;

SELECT voice, count(*) AS artists, count(*) FILTER (WHERE reviewed) AS reviewed
FROM artist_voice GROUP BY voice ORDER BY artists DESC;

\if :apply
    COMMIT;
    \echo Saved.
\else
    ROLLBACK;
    \echo Nothing was saved. Add -v apply=yes to save the changes.
\endif
