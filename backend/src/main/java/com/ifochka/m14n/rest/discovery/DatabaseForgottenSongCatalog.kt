package com.ifochka.m14n.rest.discovery

import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class DatabaseForgottenSongCatalog(
    private val jdbcClient: JdbcClient,
) : ForgottenSongCatalog {
    private val sql = ClassPathResource("sql/forgotten-songs.sql").getContentAsString(Charsets.UTF_8)

    override fun songsOf(genre: Genre): List<ForgottenSong> =
        jdbcClient
            .sql(sql)
            .withQueryTimeout(QUERY_TIMEOUT_SECONDS)
            .param("charts", genre.charts)
            .query { row, _ ->
                ForgottenSong(
                    title = row.getString("title"),
                    artist = row.getString("artist"),
                    year = row.getInt("year"),
                    bestPlaceInGenre = row.getInt("best"),
                    weeksInGenre = row.getInt("weeks"),
                )
            }.list()

    private companion object {
        const val QUERY_TIMEOUT_SECONDS = 20
    }
}
