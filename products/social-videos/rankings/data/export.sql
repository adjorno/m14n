-- Exports the Hot 100 for the videos. Changes nothing.
-- Use a restored copy of the database and start it in the folder of the rankings:
--
--   mkdir -p export
--   psql <connection> -f data/export.sql
\set ON_ERROR_STOP on
\copy (SELECT _id, name FROM artist) TO 'export/artists.tsv'
\copy (SELECT _id, title, artist_id FROM track) TO 'export/tracks.tsv'
\copy (SELECT collaboration_artist_id, member_artist_id FROM artist_relation ORDER BY _id) TO 'export/members.tsv'
\copy (SELECT week.date, chart_track._rank, chart_track.track_id FROM chart_track JOIN chart_list ON chart_list._id = chart_track.chart_list_id JOIN week ON week.week_id = chart_list.week_id JOIN chart ON chart._id = chart_list.chart_id WHERE chart.name = 'Hot 100' ORDER BY week.date, chart_track._rank) TO 'export/entries.tsv'
