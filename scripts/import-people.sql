-- Adds people and their links to artists from a private file, or updates them. The file never belongs in a public repository.
-- A row is skipped when the id and the name of the artist do not fit together.
-- Shows what would change. Changes the database only when it is called with -v apply=yes.
--
--   psql <connection> -f scripts/import-people.sql < people.tsv
\set ON_ERROR_STOP on
\if :{?apply}
\else
    \set apply no
\endif

BEGIN;

CREATE TEMP TABLE entry (
    artist_id BIGINT, artist_name TEXT, source_id TEXT, known_as TEXT,
    first_name TEXT, middle_name TEXT, last_name TEXT, full_name TEXT, gender TEXT,
    role TEXT, first_year INT, last_year INT, source TEXT,
    PRIMARY KEY (artist_id, source_id)
) ON COMMIT DROP;
-- Names contain quotation marks, so a character that never occurs is used for quoting.
\copy entry FROM pstdin WITH (FORMAT csv, DELIMITER E'\t', QUOTE E'\b', HEADER MATCH)

\echo Skipped, because the artist has another name or does not exist (at most 20 are shown):
SELECT entry.artist_id, entry.artist_name, artist.name AS name_in_database
FROM entry LEFT JOIN artist ON artist._id = entry.artist_id
WHERE artist.name IS DISTINCT FROM entry.artist_name
GROUP BY 1, 2, 3 ORDER BY 1 LIMIT 20;
DELETE FROM entry WHERE NOT EXISTS (SELECT FROM artist WHERE _id = artist_id AND name = artist_name);

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM entry) THEN
        RAISE EXCEPTION 'No row fits an artist in the database.';
    END IF;
END $$;

INSERT INTO person (source_id, known_as, first_name, middle_name, last_name, full_name, gender)
SELECT DISTINCT ON (source_id) source_id, known_as, first_name, middle_name, last_name, full_name, gender
FROM entry ORDER BY source_id, artist_id
ON CONFLICT (source_id) DO UPDATE SET
    known_as = excluded.known_as, first_name = excluded.first_name, middle_name = excluded.middle_name,
    last_name = excluded.last_name, full_name = excluded.full_name, gender = excluded.gender;

INSERT INTO artist_person (artist_id, person_id, role, first_year, last_year, source)
SELECT artist_id, person._id, role, first_year, last_year, source
FROM entry JOIN person USING (source_id)
ON CONFLICT (artist_id, person_id) DO UPDATE SET
    role = excluded.role, first_year = excluded.first_year, last_year = excluded.last_year, source = excluded.source;

SELECT (SELECT count(*) FROM entry) AS rows_used,
       (SELECT count(*) FROM person) AS people,
       (SELECT count(*) FROM person WHERE first_name IS NOT NULL) AS with_real_name,
       (SELECT count(*) FROM person WHERE gender IS NOT NULL) AS with_gender,
       (SELECT count(*) FROM artist_person) AS links,
       (SELECT count(DISTINCT artist_id) FROM artist_person) AS artists;

\if :apply
    COMMIT;
    \echo Saved.
\else
    ROLLBACK;
    \echo Nothing was saved. Add -v apply=yes to save the changes.
\endif
