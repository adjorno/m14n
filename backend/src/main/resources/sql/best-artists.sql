-- Counts like GLOBAL_RANK_ARTIST: every artist of a song gets a share, and the joint name keeps the full points.
WITH song AS (
    SELECT chart_track.track_id, sum(power(greatest(chart.list_size + 1 - chart_track._rank, 0), 2)) AS points
    FROM chart_list
    JOIN chart ON chart._id = chart_list.chart_id
    JOIN week ON week.week_id = chart_list.week_id
    JOIN chart_track ON chart_track.chart_list_id = chart_list._id
    WHERE chart_list.chart_id = :chartId AND week.date BETWEEN :from AND :to
    GROUP BY chart_track.track_id
), performer AS (
    SELECT _id AS named_artist_id, _id AS artist_id, 1 AS split_by FROM artist
    UNION ALL
    SELECT
        collaboration_artist_id,
        member_artist_id,
        greatest(count(*) OVER (PARTITION BY collaboration_artist_id), 2)
    FROM artist_relation
)
SELECT artist._id AS artist_id, artist.name, round(sum(song.points / performer.split_by)) AS points, count(*) AS songs
FROM song
JOIN track ON track._id = song.track_id
JOIN performer ON performer.named_artist_id = track.artist_id
JOIN artist ON artist._id = performer.artist_id
GROUP BY artist._id, artist.name
ORDER BY sum(song.points / performer.split_by) DESC, artist._id
LIMIT :size
