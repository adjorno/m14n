-- Merges the approved duplicates from duplicates/artists.tsv (adjorno/billibdata) into one artist each.
-- The songs, the links, the people and the voice move to the artist that is kept. Running it again changes nothing.
-- The other names are remembered in DUPLICATE_ARTIST, so that new charts do not create the duplicates again.
-- Shows what would change. Changes the database only when it is called with -v apply=yes.
--
--   psql <connection> -f scripts/merge-duplicate-artists.sql < duplicates/artists.tsv
\set ON_ERROR_STOP on
\if :{?apply}
\else
    \set apply no
\endif

BEGIN;
LOCK TABLE artist, track, artist_relation, artist_person, artist_voice, duplicate_artist IN SHARE ROW EXCLUSIVE MODE;

CREATE TEMP TABLE duplicate (
    artist TEXT NOT NULL,
    duplicate TEXT PRIMARY KEY,
    source TEXT NOT NULL,
    decision TEXT NOT NULL CHECK (decision IN ('approved', 'rejected'))
) ON COMMIT DROP;
-- Names contain quotation marks, so a character that never occurs is used for quoting.
\copy duplicate FROM pstdin WITH (FORMAT csv, DELIMITER E'\t', QUOTE E'\b', HEADER MATCH)

DELETE FROM duplicate_artist USING duplicate WHERE decision = 'rejected' AND duplicate_name = duplicate;
DELETE FROM duplicate WHERE decision = 'rejected';

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM duplicate) THEN
        RAISE EXCEPTION 'The list contains no approved duplicates.';
    END IF;
    IF EXISTS (SELECT FROM duplicate kept JOIN duplicate removed ON kept.artist = removed.duplicate) THEN
        RAISE EXCEPTION 'An artist is listed as the name to keep and as a duplicate.';
    END IF;
END $$;

CREATE TEMP TABLE merge ON COMMIT DROP AS
SELECT removed._id AS removed_id, kept._id AS kept_id, kept.name AS kept_name
FROM duplicate
JOIN artist removed ON removed.name = duplicate.duplicate
JOIN artist kept ON kept.name = duplicate.artist;
CREATE UNIQUE INDEX ON merge (removed_id);
ANALYZE merge;

\echo Songs that both names have. Merge them first with merge-duplicate-songs.sql:
SELECT track.title, coalesce(merge.kept_name, track.artist_name) AS artist
FROM track LEFT JOIN merge ON merge.removed_id = track.artist_id
WHERE coalesce(merge.kept_id, track.artist_id) IN (SELECT kept_id FROM merge)
GROUP BY track.title, coalesce(merge.kept_name, track.artist_name)
HAVING count(*) > 1;

SELECT (SELECT count(*) FROM duplicate) AS listed,
       (SELECT count(*) FROM duplicate JOIN artist ON name = duplicate.artist) AS remembered,
       (SELECT count(*) FROM merge) AS duplicates_to_merge,
       (SELECT count(DISTINCT kept_id) FROM merge) AS artists_kept,
       (SELECT count(*) FROM track WHERE artist_id IN (SELECT removed_id FROM merge)) AS songs_moved,
       (SELECT count(*) FROM artist_relation
        WHERE collaboration_artist_id IN (SELECT removed_id FROM merge)
           OR member_artist_id IN (SELECT removed_id FROM merge)) AS links_moved;

UPDATE track SET artist_id = kept_id, artist_name = kept_name FROM merge WHERE artist_id = removed_id;

CREATE TEMP TABLE moved ON COMMIT DROP AS
SELECT relation._id,
       coalesce(joint.kept_id, relation.collaboration_artist_id) AS collaboration_artist_id,
       coalesce(member.kept_id, relation.member_artist_id) AS member_artist_id
FROM artist_relation relation
LEFT JOIN merge joint ON joint.removed_id = relation.collaboration_artist_id
LEFT JOIN merge member ON member.removed_id = relation.member_artist_id
WHERE joint.removed_id IS NOT NULL OR member.removed_id IS NOT NULL;

DELETE FROM artist_relation USING moved WHERE artist_relation._id = moved._id;
INSERT INTO artist_relation (collaboration_artist_id, member_artist_id)
SELECT DISTINCT collaboration_artist_id, member_artist_id
FROM moved
WHERE collaboration_artist_id <> member_artist_id
ON CONFLICT DO NOTHING;

UPDATE duplicate_artist SET artist_id = kept_id FROM merge WHERE artist_id = removed_id;
INSERT INTO duplicate_artist (duplicate_name, artist_id)
SELECT duplicate.duplicate, artist._id FROM duplicate JOIN artist ON name = duplicate.artist
ON CONFLICT (duplicate_name) DO UPDATE SET artist_id = excluded.artist_id;

INSERT INTO artist_person (artist_id, person_id, role, first_year, last_year, source)
SELECT kept_id, person_id, role, first_year, last_year, source
FROM artist_person JOIN merge ON removed_id = artist_id
ON CONFLICT DO NOTHING;
INSERT INTO artist_voice (artist_id, voice, reviewed)
SELECT kept_id, voice, reviewed
FROM artist_voice JOIN merge ON removed_id = artist_id
ORDER BY reviewed DESC
ON CONFLICT DO NOTHING;

DELETE FROM artist USING merge WHERE artist._id = removed_id;

\if :apply
    SELECT refresh_global_rankings();
    COMMIT;
    \echo Saved.
\else
    ROLLBACK;
    \echo Nothing was saved. Add -v apply=yes to save the changes.
\endif
