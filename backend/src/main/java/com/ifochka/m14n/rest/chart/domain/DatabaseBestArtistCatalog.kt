package com.ifochka.m14n.rest.chart.domain

import com.ifochka.m14n.data.model.Artist
import com.ifochka.m14n.data.model.BestArtist
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class DatabaseBestArtistCatalog(
    private val jdbcClient: JdbcClient,
) : BestArtistCatalog {
    private val sql = ClassPathResource("sql/best-artists.sql").getContentAsString(Charsets.UTF_8)

    // The dates are stored as text, so they are compared as text.
    override fun find(
        chartId: Long,
        from: LocalDate?,
        to: LocalDate?,
        size: Int,
    ): List<BestArtist> =
        jdbcClient
            .sql(sql)
            .withQueryTimeout(QUERY_TIMEOUT_SECONDS)
            .param("chartId", chartId)
            .param("from", from?.toString() ?: FIRST_DATE)
            .param("to", to?.toString() ?: LAST_DATE)
            .param("size", size)
            .query { row, _ ->
                BestArtist(
                    artist = Artist(id = row.getLong("artist_id"), name = row.getString("name")),
                    points = row.getLong("points"),
                    songs = row.getInt("songs"),
                )
            }.list()

    private companion object {
        const val FIRST_DATE = "0000-01-01"
        const val LAST_DATE = "9999-12-31"
        const val QUERY_TIMEOUT_SECONDS = 5
    }
}
