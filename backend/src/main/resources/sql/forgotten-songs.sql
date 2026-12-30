-- Known once: top 10 of the genre, or top 20 there and also in the Hot 100, but no top 10 hit in the Hot 100.
-- Forgotten: the artist had at most 5 songs, duets included, and was gone about 6 years later.
WITH genre_chart AS (
    SELECT chart_genre.chart_id, COALESCE(CAST(chart_genre.first_date AS TEXT), '') AS first_date
    FROM chart_genre
    JOIN genre ON genre._id = chart_genre.genre_id
    WHERE genre.name = :genre
), per_chart AS (
    SELECT chart_track.track_id, chart.name AS chart, COALESCE(week.date >= genre_chart.first_date, FALSE) AS in_genre,
        MIN(chart_track._rank) AS best, COUNT(*) AS weeks, MIN(week.date) AS first_date
    FROM chart_track
    JOIN chart_list ON chart_list._id = chart_track.chart_list_id
    JOIN chart ON chart._id = chart_list.chart_id
    JOIN week ON week.week_id = chart_list.week_id
    LEFT JOIN genre_chart ON genre_chart.chart_id = chart_list.chart_id
    WHERE chart_track.track_id IN (
        SELECT genre_track.track_id
        FROM chart_track genre_track
        JOIN chart_list genre_list ON genre_list._id = genre_track.chart_list_id
        JOIN genre_chart ON genre_chart.chart_id = genre_list.chart_id
        WHERE genre_track._rank <= 20
    )
    GROUP BY chart_track.track_id, chart.name, in_genre
), song AS (
    SELECT track_id,
        MIN(first_date) AS first_date,
        MIN(best) FILTER (WHERE chart = 'Hot 100') AS hot_100,
        (ARRAY_AGG(best ORDER BY weeks DESC, best) FILTER (WHERE in_genre AND best <= 20 AND weeks >= 10))[1] AS best,
        MAX(weeks) FILTER (WHERE in_genre AND best <= 20 AND weeks >= 10) AS weeks
    FROM per_chart
    GROUP BY track_id
), known AS (
    SELECT track.title, track.artist_id, song.best, song.weeks, CAST(LEFT(song.first_date, 4) AS INTEGER) AS year
    FROM song
    JOIN track ON track._id = song.track_id
    WHERE song.weeks IS NOT NULL AND COALESCE(song.hot_100, 101) > 10 AND (song.best <= 10 OR song.hot_100 IS NOT NULL)
), member AS (
    SELECT artist_id, artist_id AS member_id FROM known
    UNION
    SELECT known.artist_id, relation.member_artist_id
    FROM known
    JOIN artist_relation relation ON relation.collaboration_artist_id = known.artist_id
), performer AS (
    SELECT artist_id, member_id, member_id AS performer_id FROM member
    UNION
    SELECT member.artist_id, member.member_id, relation.collaboration_artist_id
    FROM member
    JOIN artist_relation relation ON relation.member_artist_id = member.member_id
), career AS (
    SELECT artist_id, MAX(songs) AS songs
    FROM (
        SELECT performer.artist_id, performer.member_id, COUNT(*) AS songs
        FROM performer
        JOIN track ON track.artist_id = performer.performer_id
        GROUP BY performer.artist_id, performer.member_id
    ) songs_of_member
    GROUP BY artist_id
    HAVING MAX(songs) <= 5
), last_seen AS (
    SELECT career.artist_id, CAST(LEFT(MAX(week.date), 4) AS INTEGER) AS year
    FROM career
    JOIN performer ON performer.artist_id = career.artist_id
    JOIN track ON track.artist_id = performer.performer_id
    JOIN chart_track ON chart_track.track_id = track._id
    JOIN chart_list ON chart_list._id = chart_track.chart_list_id
    JOIN week ON week.week_id = chart_list.week_id
    GROUP BY career.artist_id
)
SELECT known.title, artist.name AS artist, known.year, known.best, known.weeks
FROM known
JOIN last_seen ON last_seen.artist_id = known.artist_id
JOIN artist ON artist._id = known.artist_id
WHERE last_seen.year - known.year <= 6
