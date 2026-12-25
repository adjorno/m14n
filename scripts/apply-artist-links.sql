-- Makes ARTIST_RELATION equal to the approved links in artist-links/decisions.tsv of adjorno/billibdata.
-- Shows what would change. Changes the database only when it is called with -v apply=yes.
--
--   psql <connection> -f scripts/apply-artist-links.sql < decisions.tsv
\set ON_ERROR_STOP on
\if :{?apply}
\else
    \set apply no
\endif

BEGIN;
LOCK TABLE artist_relation IN SHARE ROW EXCLUSIVE MODE;

CREATE TEMP TABLE decision (
    joint_name TEXT NOT NULL,
    artist TEXT NOT NULL CHECK (artist <> joint_name),
    decision TEXT NOT NULL CHECK (decision IN ('approved', 'rejected')),
    source TEXT NOT NULL,
    date DATE NOT NULL,
    PRIMARY KEY (joint_name, artist)
) ON COMMIT DROP;

-- Names contain quotation marks, so a character that never occurs is used for quoting.
\copy decision FROM pstdin WITH (FORMAT csv, HEADER, DELIMITER E'\t', QUOTE E'\b')

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM decision) THEN
        RAISE EXCEPTION 'The file contains no decisions.';
    END IF;
END $$;

CREATE TEMP TABLE wanted ON COMMIT DROP AS
SELECT joint._id AS collaboration_artist_id, member._id AS member_artist_id, track._id AS track_id
FROM decision
JOIN artist joint ON joint.name = decision.joint_name
JOIN artist member ON member.name = decision.artist
JOIN track ON track.artist_id = joint._id
WHERE decision.decision = 'approved';

\echo Decisions with a name that is not in the database (at most 20 are shown):
SELECT joint_name, artist
FROM decision
WHERE NOT EXISTS (SELECT FROM artist WHERE name = joint_name)
   OR NOT EXISTS (SELECT FROM artist WHERE name = decision.artist)
ORDER BY joint_name, artist
LIMIT 20;

WITH removed AS (
    DELETE FROM artist_relation relation
    WHERE NOT EXISTS (
        SELECT FROM wanted
        WHERE wanted.collaboration_artist_id = relation.collaboration_artist_id
          AND wanted.member_artist_id = relation.member_artist_id
          AND wanted.track_id = relation.track_id
    )
    RETURNING 1
), added AS (
    INSERT INTO artist_relation (collaboration_artist_id, member_artist_id, track_id)
    SELECT collaboration_artist_id, member_artist_id, track_id FROM wanted
    ON CONFLICT DO NOTHING
    RETURNING 1
)
SELECT (SELECT count(*) FROM removed) AS removed, (SELECT count(*) FROM added) AS added;

SELECT count(*) AS rows_after,
       count(DISTINCT (collaboration_artist_id, member_artist_id)) AS links_after
FROM artist_relation;

\if :apply
    COMMIT;
    \echo Saved.
\else
    ROLLBACK;
    \echo Nothing was saved. Add -v apply=yes to save the changes.
\endif
