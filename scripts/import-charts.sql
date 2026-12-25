-- Imports weekly chart files of adjorno/billibdata. Missing charts are added.
-- Charts that exist but differ are only listed, unless it is called with -v replace=yes. Then the file wins.
-- Shows what would change. Changes the database only when it is called with -v apply=yes.
--
-- Every file has to be one line. In Git Bash:
--   for f in <files>; do tr -d '\r\n' < "$f"; echo; done | psql <connection> -f scripts/import-charts.sql
\set ON_ERROR_STOP on
\if :{?apply}
\else
    \set apply no
\endif
\if :{?replace}
\else
    \set replace no
\endif

BEGIN;
LOCK TABLE chart_list, chart_track IN SHARE ROW EXCLUSIVE MODE;

CREATE TEMP TABLE chart_file (content JSONB NOT NULL) ON COMMIT DROP;
-- Characters that never occur are used as delimiter and for quoting, so that every line is read unchanged.
\copy chart_file FROM pstdin WITH (FORMAT csv, DELIMITER E'\x01', QUOTE E'\b')

CREATE TEMP TABLE entry ON COMMIT DROP AS
SELECT content ->> 'name' AS chart_name,
       (content ->> 'chart_date')::DATE::TEXT AS date,
       (song ->> 'rank')::INTEGER AS rank,
       trim(song ->> 'title') AS title,
       trim(song ->> 'artist') AS artist,
       CASE WHEN song -> 'position' ->> 'Last Week' ~ '^\d+$'
            THEN (song -> 'position' ->> 'Last Week')::INTEGER ELSE 0 END AS last_week_rank
FROM chart_file, jsonb_array_elements(content -> 'tracks') song;

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM entry) THEN
        RAISE EXCEPTION 'The files contain no songs.';
    END IF;
    IF EXISTS (SELECT FROM chart_file WHERE jsonb_array_length(content -> 'tracks') = 0) THEN
        RAISE EXCEPTION 'A file contains no songs.';
    END IF;
    IF EXISTS (SELECT FROM entry WHERE chart_name NOT IN (SELECT name FROM chart)) THEN
        RAISE EXCEPTION 'A file belongs to a chart that is not in the database.';
    END IF;
    IF EXISTS (SELECT FROM entry GROUP BY chart_name, date, rank HAVING count(*) > 1) THEN
        RAISE EXCEPTION 'A chart contains a position twice.';
    END IF;
END $$;

SELECT count(*) AS artists_before, max(_id) AS last_artist FROM artist \gset
SELECT count(*) AS tracks_before, max(_id) AS last_track FROM track \gset

-- A name that differs only in capital letters is not added again.
INSERT INTO artist (name)
SELECT DISTINCT ON (lower(artist)) artist FROM entry
WHERE NOT EXISTS (SELECT FROM artist known WHERE known.name_normalized = lower(entry.artist))
ORDER BY lower(artist), artist;

ALTER TABLE entry ADD artist_id BIGINT, ADD track_id BIGINT;
UPDATE entry SET artist_id = (
    SELECT _id FROM artist WHERE name_normalized = lower(entry.artist)
    ORDER BY name = entry.artist DESC, _id LIMIT 1
);
CREATE INDEX ON entry (artist_id);

INSERT INTO track (title, artist_id, artist_name)
SELECT DISTINCT ON (lower(entry.title), entry.artist_id) entry.title, entry.artist_id, artist.name
FROM entry JOIN artist ON artist._id = entry.artist_id
WHERE NOT EXISTS (
    SELECT FROM track WHERE track.artist_id = entry.artist_id AND lower(track.title) = lower(entry.title)
)
ORDER BY lower(entry.title), entry.artist_id, entry.title;

UPDATE entry SET track_id = (
    SELECT _id FROM track WHERE track.artist_id = entry.artist_id AND lower(track.title) = lower(entry.title)
    ORDER BY track.title = entry.title DESC, _id LIMIT 1
);

INSERT INTO week (date)
SELECT DISTINCT date FROM entry
WHERE NOT EXISTS (SELECT FROM week WHERE week.date = entry.date)
ORDER BY date;

CREATE TEMP TABLE target ON COMMIT DROP AS
SELECT DISTINCT entry.chart_name, entry.date, chart._id AS chart_id, week.week_id, chart_list._id AS existing_id
FROM entry
JOIN chart ON chart.name = entry.chart_name
JOIN week ON week.date = entry.date
LEFT JOIN chart_list ON chart_list.chart_id = chart._id AND chart_list.week_id = week.week_id;

INSERT INTO chart_list (chart_id, week_id)
SELECT chart_id, week_id FROM target WHERE existing_id IS NULL ORDER BY date, chart_id;

CREATE TEMP TABLE wanted ON COMMIT DROP AS
SELECT chart_list._id AS chart_list_id, entry.rank, entry.track_id, entry.last_week_rank,
       target.existing_id IS NOT NULL AS existed, entry.chart_name, entry.date
FROM entry
JOIN target USING (chart_name, date)
JOIN chart_list ON chart_list.chart_id = target.chart_id AND chart_list.week_id = target.week_id;

CREATE TEMP TABLE difference ON COMMIT DROP AS
SELECT target.existing_id AS chart_list_id, target.chart_name, target.date, rank
FROM target
JOIN (
    SELECT chart_list_id, rank, track_id FROM wanted WHERE existed
    EXCEPT SELECT chart_list_id, _rank, track_id FROM chart_track
    UNION
    (SELECT chart_list_id, _rank, track_id FROM chart_track WHERE chart_list_id IN (SELECT existing_id FROM target)
     EXCEPT SELECT chart_list_id, rank, track_id FROM wanted)
) changed ON changed.chart_list_id = target.existing_id
GROUP BY 1, 2, 3, 4;

\echo Existing charts that differ from their file (at most 30 are shown):
SELECT chart_name, date, count(*) AS positions FROM difference
GROUP BY 1, 2 ORDER BY 3 DESC, 1, 2 LIMIT 30;

\if :replace
    DELETE FROM chart_track USING difference
    WHERE chart_track.chart_list_id = difference.chart_list_id AND chart_track._rank = difference.rank;
\endif

INSERT INTO chart_track (track_id, chart_list_id, _rank, last_week_rank)
SELECT track_id, chart_list_id, rank, last_week_rank FROM wanted
WHERE NOT existed
   OR (:'replace' = 'yes' AND (chart_list_id, rank) IN (SELECT chart_list_id, rank FROM difference))
ORDER BY chart_list_id, rank;

SELECT (SELECT count(*) FROM target WHERE existing_id IS NULL) AS charts_added,
       (SELECT count(*) FROM wanted WHERE NOT existed) AS positions_added,
       (SELECT count(*) FROM artist) - :artists_before AS new_artists,
       (SELECT count(*) FROM track) - :tracks_before AS new_songs,
       (SELECT count(DISTINCT chart_list_id) FROM difference) AS charts_different,
       :'replace' AS replaced;

\if :apply
    SELECT refresh_global_rankings();
    COMMIT;
    \echo Saved.
\else
    ROLLBACK;
    \echo Nothing was saved. Add -v apply=yes to save the changes.
\endif
