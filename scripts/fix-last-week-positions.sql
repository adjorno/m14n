-- Corrects the position of the last week where a whole chart contains wrong values, for example the best position instead.
-- The right value is the position of the song in the chart of the week before, or 0 if it was not there.
-- Run it after import-charts.sql, because some files of adjorno/billibdata contain the wrong values.
-- Shows what would change. Changes the database only when it is called with -v apply=yes.
--
--   psql <connection> -f scripts/fix-last-week-positions.sql
\set ON_ERROR_STOP on
\if :{?apply}
\else
    \set apply no
\endif

BEGIN;
LOCK TABLE chart_list, chart_track IN SHARE ROW EXCLUSIVE MODE;

CREATE TEMP TABLE weekly_chart ON COMMIT DROP AS
SELECT chart_list._id AS chart_list_id, chart.name AS chart_name, week.date::DATE AS date,
       lag(chart_list._id) OVER (PARTITION BY chart._id ORDER BY week.date) AS previous_id,
       week.date::DATE - lag(week.date::DATE) OVER (PARTITION BY chart._id ORDER BY week.date) AS days
FROM chart_list
JOIN chart ON chart._id = chart_list.chart_id
JOIN week ON week.week_id = chart_list.week_id;

CREATE TEMP TABLE position ON COMMIT DROP AS
SELECT current._id AS chart_track_id, weekly_chart.chart_list_id, chart_name, date, days,
       current.last_week_rank AS stored, coalesce(previous._rank, 0) AS calculated
FROM weekly_chart
JOIN chart_track current ON current.chart_list_id = weekly_chart.chart_list_id
LEFT JOIN chart_track previous
    ON previous.chart_list_id = weekly_chart.previous_id AND previous.track_id = current.track_id;

-- Correct charts differ in a few songs at most, usually because of merged duplicates. These values stay as they are.
CREATE TEMP TABLE wrong_chart ON COMMIT DROP AS
SELECT chart_list_id, chart_name, date, days FROM position
GROUP BY 1, 2, 3, 4
HAVING avg((stored <> calculated)::INTEGER) > 0.25;

\echo Charts that differ and stay as they are, because the week before is not in the database:
SELECT chart_name, date, days AS days_since_previous FROM wrong_chart WHERE days IS NULL OR days > 10 ORDER BY 1, 2;
DELETE FROM wrong_chart WHERE days IS NULL OR days > 10;

\echo Charts to correct:
SELECT chart_name, count(DISTINCT date) AS weeks, min(date) AS first, max(date) AS last,
       count(*) FILTER (WHERE stored <> calculated) AS positions
FROM position JOIN wrong_chart USING (chart_list_id, chart_name, date)
GROUP BY 1 ORDER BY 1;

SELECT count(*) AS total, sum(hashtextextended(concat_ws('|', _id, track_id, chart_list_id, _rank), 0)) AS checksum
FROM chart_track \gset before_

UPDATE chart_track SET last_week_rank = position.calculated
FROM position JOIN wrong_chart USING (chart_list_id)
WHERE chart_track._id = position.chart_track_id AND position.stored <> position.calculated;

\echo Songs, charts and positions are unchanged:
SELECT count(*) = :before_total
       AND sum(hashtextextended(concat_ws('|', _id, track_id, chart_list_id, _rank), 0)) = :before_checksum AS unchanged
FROM chart_track;

\if :apply
    COMMIT;
    \echo Applied.
\else
    ROLLBACK;
    \echo Preview only. Nothing was changed.
\endif
