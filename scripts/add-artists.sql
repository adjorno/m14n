-- Adds the approved artists in artist-links/new-artists.tsv of adjorno/billibdata that are not in the database yet.
-- Run it before apply-artist-links.sql, which needs these artists for their links.
-- Shows what would change. Changes the database only when it is called with -v apply=yes.
--
--   psql <connection> -f scripts/add-artists.sql < new-artists.tsv
\set ON_ERROR_STOP on
\if :{?apply}
\else
    \set apply no
\endif

BEGIN;

CREATE TEMP TABLE new_artist (
    name TEXT PRIMARY KEY CHECK (name <> ''),
    decision TEXT NOT NULL CHECK (decision IN ('approved', 'rejected')),
    source TEXT NOT NULL,
    wikidata TEXT,
    date DATE NOT NULL
) ON COMMIT DROP;

-- Names contain quotation marks, so a character that never occurs is used for quoting.
\copy new_artist FROM pstdin WITH (FORMAT csv, HEADER, DELIMITER E'\t', QUOTE E'\b')

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM new_artist) THEN
        RAISE EXCEPTION 'The file contains no artists.';
    END IF;
END $$;

\echo Not added, because the artist exists with different capital letters (at most 20 are shown):
SELECT new_artist.name, artist.name AS existing_name
FROM new_artist
JOIN artist ON artist.name_normalized = lower(new_artist.name) AND artist.name <> new_artist.name
WHERE new_artist.decision = 'approved'
ORDER BY new_artist.name
LIMIT 20;

WITH added AS (
    INSERT INTO artist (name)
    SELECT name FROM new_artist
    WHERE decision = 'approved'
      AND NOT EXISTS (SELECT FROM artist WHERE artist.name_normalized = lower(new_artist.name))
    ORDER BY name
    RETURNING 1
)
SELECT (SELECT count(*) FROM added) AS added, (SELECT count(*) FROM artist) AS artists_before;

\if :apply
    COMMIT;
    \echo Saved.
\else
    ROLLBACK;
    \echo Nothing was saved. Add -v apply=yes to save the changes.
\endif
