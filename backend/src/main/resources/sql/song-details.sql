WITH found AS (
    SELECT track._id AS track_id, track.title, artist.name AS artist,
        ROW_NUMBER() OVER (ORDER BY track.title ILIKE :wholeTitle DESC, ranking.rank NULLS LAST, track._id) AS place
    FROM track
    JOIN artist ON artist._id = track.artist_id
    LEFT JOIN global_rank_track ranking ON ranking.track_id = track._id
    WHERE track.title ILIKE :title AND artist.name ILIKE :artist
    ORDER BY place
    LIMIT :size
)
SELECT found.track_id, found.title, found.artist, chart.name AS chart,
    MIN(chart_track._rank) AS best_place,
    COUNT(*) FILTER (WHERE chart_track._rank = 1) AS weeks_at_number_one,
    COUNT(*) AS weeks,
    MIN(week.date) AS first_week,
    MAX(week.date) AS last_week
FROM found
JOIN chart_track ON chart_track.track_id = found.track_id
JOIN chart_list ON chart_list._id = chart_track.chart_list_id
JOIN chart ON chart._id = chart_list.chart_id
JOIN week ON week.week_id = chart_list.week_id
GROUP BY found.place, found.track_id, found.title, found.artist, chart.name
ORDER BY found.place, weeks DESC, chart.name
