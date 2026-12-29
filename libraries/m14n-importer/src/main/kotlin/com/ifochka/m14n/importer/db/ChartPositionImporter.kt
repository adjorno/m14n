package com.ifochka.m14n.importer.db

import com.ifochka.m14n.importer.model.BBChart
import com.ifochka.m14n.importer.util.ProgressTracker
import java.sql.Connection

class ChartPositionImporter(
    private val connection: Connection,
    private val progress: ProgressTracker,
    private val batchSize: Int = 5000,
) {
    fun importChartPositions(
        charts: List<BBChart>,
        trackMap: Map<TrackKey, Long>,
        chartMap: Map<String, Long>,
        weekMap: Map<String, Long>,
        chartListMap: Map<ChartListKey, Long>,
    ) {
        progress.log("Importing chart positions for ${charts.size} charts...")

        val insertSql =
            """
            INSERT INTO CHART_TRACK (TRACK_ID, CHART_LIST_ID, _RANK, LAST_WEEK_RANK)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (TRACK_ID, CHART_LIST_ID) DO NOTHING
            """.trimIndent()

        var totalPositions = 0
        var processedCharts = 0

        connection.prepareStatement(insertSql).use { stmt ->
            charts.forEach { chart ->
                val chartListId = findChartListId(chart, chartMap, weekMap, chartListMap)

                if (chartListId != null) {
                    chart.tracks.forEach { track ->
                        val trackId = trackMap[TrackKey(track.title.trim(), track.artist.trim())]

                        if (trackId != null) {
                            stmt.setLong(1, trackId)
                            stmt.setLong(2, chartListId)
                            stmt.setInt(3, track.rank)
                            stmt.setInt(4, parseLastWeekRank(track.position?.lastWeek))
                            stmt.addBatch()

                            totalPositions++

                            if (totalPositions % batchSize == 0) {
                                stmt.executeBatch()
                                connection.commit()
                                progress.track("Chart Positions", totalPositions, charts.sumOf { it.tracks.size })
                            }
                        }
                    }
                }

                processedCharts++
            }

            // Execute remaining batch
            if (totalPositions % batchSize != 0) {
                stmt.executeBatch()
                connection.commit()
            }
        }

        progress.track("Chart Positions", totalPositions, totalPositions)
        progress.log("Imported $totalPositions chart positions from $processedCharts charts")
    }

    private fun findChartListId(
        chart: BBChart,
        chartMap: Map<String, Long>,
        weekMap: Map<String, Long>,
        chartListMap: Map<ChartListKey, Long>,
    ): Long? =
        chartMap[chart.name]?.let { chartId ->
            weekMap[chart.date]?.let { weekId -> chartListMap[ChartListKey(chartId, weekId)] }
        }

    private fun parseLastWeekRank(lastWeekStr: String?): Int =
        when {
            lastWeekStr == null -> 0
            lastWeekStr == "--" -> 0
            lastWeekStr.startsWith("*") -> 0
            lastWeekStr.startsWith("RE") -> 0
            lastWeekStr.startsWith("NEW") -> 0
            else -> lastWeekStr.trim().toIntOrNull() ?: 0
        }

    fun refreshMaterializedViews() {
        progress.log("Refreshing materialized views...")

        connection.createStatement().use { stmt ->
            stmt.execute("REFRESH MATERIALIZED VIEW CONCURRENTLY GLOBAL_RANK_TRACK")
            progress.log("Refreshed GLOBAL_RANK_TRACK")

            stmt.execute("REFRESH MATERIALIZED VIEW CONCURRENTLY GLOBAL_RANK_ARTIST")
            progress.log("Refreshed GLOBAL_RANK_ARTIST")
        }

        connection.commit()
        progress.log("Materialized views refreshed successfully")
    }
}
