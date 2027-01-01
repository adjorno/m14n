-- Songs for every genre and year, for the front page of the website (#513).
-- Pop: the five biggest songs of the Hot 100. Other genres: two known songs, and three that never entered the Hot 100.
-- psql -qAt -d m14ndb -f scripts/song-picks.sql > website/src/picks.json
-- This only reads from the database.

\set ON_ERROR_STOP on
SET default_transaction_read_only = on;

WITH genre (position, name, chart_name) AS (
    VALUES (1, 'Pop', 'Hot 100'), (2, 'Rock', 'Alternative'), (3, 'Dance', 'Club'),
           (4, 'Hip-hop', 'Rap'), (5, 'R&B', 'Hip-Hop'), (6, 'Country', 'Country')
),
song_on_chart AS (
    SELECT chart.name AS chart_name, track_id, min(week.date::date) AS entered,
           count(*) AS weeks, min(_rank) AS best, sum(100.0 / _rank) AS points
    FROM chart_track
    JOIN chart_list ON chart_list._id = chart_list_id
    JOIN week USING (week_id)
    JOIN chart ON chart._id = chart_id
    WHERE chart.name IN (SELECT chart_name FROM genre)
    GROUP BY chart.name, track_id
),
candidate AS (
    SELECT genre.name AS genre, extract(year FROM song.entered)::int AS year, title, artist.name AS artist,
           hot.track_id IS NOT NULL AS known,
           coalesce(hot.points, song.weeks) AS score,
           coalesce(hot.best, song.best) AS best,
           coalesce(hot.weeks, song.weeks) AS weeks
    FROM genre
    JOIN song_on_chart song USING (chart_name)
    JOIN track ON track._id = song.track_id
    JOIN artist ON artist._id = track.artist_id
    LEFT JOIN song_on_chart hot ON hot.track_id = song.track_id AND hot.chart_name = 'Hot 100'
    WHERE hot.track_id IS NULL
       OR (abs(hot.entered - song.entered) <= 365 AND song.weeks >= 12 AND song.best <= 10)
),
best_of_artist AS (
    SELECT DISTINCT ON (genre, year, known, artist) *
    FROM candidate ORDER BY genre, year, known, artist, score DESC, best, title
),
ranked AS (
    SELECT *, row_number() OVER (PARTITION BY genre, year, known ORDER BY score DESC, best, title) AS place
    FROM best_of_artist
),
list AS (
    SELECT genre, year, json_agg(json_build_object(
               'title', title, 'artist', artist, 'best', best, 'weeks', weeks, 'known', known
           ) ORDER BY known DESC, place) AS songs
    FROM ranked WHERE place <= CASE WHEN genre = 'Pop' THEN 5 WHEN known THEN 2 ELSE 3 END
    GROUP BY genre, year
    HAVING count(*) = 5
)
SELECT json_object_agg(genre, years ORDER BY position)
FROM (SELECT genre, json_object_agg(year, songs ORDER BY year) AS years FROM list GROUP BY genre) by_genre
JOIN genre ON genre.name = by_genre.genre;
