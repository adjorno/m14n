package com.ifochka.m14n.rest.catalog.domain

object TrackUtils {
    @JvmStatic
    fun asTrackIds(tracks: List<Track>): List<Long> = tracks.mapNotNull { it.id }

    @JvmStatic
    fun getBestTracksQuery(
        hasFrom: Boolean,
        hasTo: Boolean,
    ): String {
        val theQueryBuilder = StringBuilder(
            "SELECT TRACK._ID, TRACK.TITLE, TRACK.ARTIST_ID, TRACK.ARTIST_NAME, " +
                "TRACK.FIRST_CHART_DATE, TRACK.PEAK_GLOBAL_RANK, TRACK.TOTAL_WEEKS_ON_CHART, " +
                "ARTIST._ID, ARTIST.NAME, ARTIST.NAME_NORMALIZED " +
                "FROM CHART_LIST " +
                "INNER JOIN CHART_TRACK ON CHART_LIST._ID = CHART_TRACK.CHART_LIST_ID " +
                "INNER JOIN CHART ON CHART._ID = CHART_LIST.CHART_ID " +
                "INNER JOIN TRACK ON TRACK._ID = CHART_TRACK.TRACK_ID " +
                "INNER JOIN WEEK ON WEEK.WEEK_ID = CHART_LIST.WEEK_ID " +
                "INNER JOIN ARTIST ON ARTIST._ID = TRACK.ARTIST_ID " +
                "WHERE CHART_LIST.CHART_ID = :chartId ",
        )
        if (hasFrom) {
            theQueryBuilder.append("AND WEEK.DATE > :from ")
        }
        if (hasTo) {
            theQueryBuilder.append("AND WEEK.DATE < :to ")
        }
        theQueryBuilder.append(
            "GROUP BY TRACK._ID, TRACK.TITLE, TRACK.ARTIST_ID, TRACK.ARTIST_NAME, " +
                "TRACK.FIRST_CHART_DATE, TRACK.PEAK_GLOBAL_RANK, TRACK.TOTAL_WEEKS_ON_CHART, " +
                "ARTIST._ID, ARTIST.NAME, ARTIST.NAME_NORMALIZED " +
                "ORDER BY SUM(POWER(GREATEST(CHART.LIST_SIZE + 1 - CHART_TRACK._RANK, 0), 2)) DESC, TRACK._ID ",
        )
        theQueryBuilder.append("LIMIT :size")

        return theQueryBuilder.toString()
    }

    @JvmStatic
    fun findTrack(
        tracks: List<Track>,
        trackId: Long,
    ): Track? {
        for (theTrack in tracks) {
            if (theTrack.id == trackId) {
                return theTrack
            }
        }
        return null
    }
}
