package com.ifochka.m14n.rest.discovery

import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class DatabaseSongDetailsCatalog(
    private val jdbcClient: JdbcClient,
) : SongDetailsCatalog {
    private val sql = ClassPathResource("sql/song-details.sql").getContentAsString(Charsets.UTF_8)

    override fun find(
        title: SearchText,
        artist: SearchText?,
    ): List<SongDetails> =
        jdbcClient
            .sql(sql)
            .withQueryTimeout(QUERY_TIMEOUT_SECONDS)
            .param("title", if (title.hasLongWord) title.pattern else title.wholePattern)
            .param("wholeTitle", title.wholePattern)
            .param("artist", artist?.pattern ?: "%")
            .param("size", MAX_SONGS)
            .query { row, _ ->
                row.getLong("track_id") to SongDetails(
                    title = row.getString("title"),
                    artist = row.getString("artist"),
                    charts = listOf(
                        ChartResult(
                            chart = row.getString("chart"),
                            bestPlace = row.getInt("best_place"),
                            weeksAtNumberOne = row.getInt("weeks_at_number_one"),
                            weeks = row.getInt("weeks"),
                            firstWeek = row.getString("first_week"),
                            lastWeek = row.getString("last_week"),
                        ),
                    ),
                )
            }.list()
            .groupBy({ (id, _) -> id }, { (_, song) -> song })
            .values
            .map { songs -> songs.first().copy(charts = songs.flatMap { it.charts }) }

    private companion object {
        const val MAX_SONGS = 5
        const val QUERY_TIMEOUT_SECONDS = 5
    }
}
