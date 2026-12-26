package com.ifochka.m14n.rest.notification.telegram

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClient
import java.time.LocalDate

interface M14nApi {
    /** The chart of the week that contains the date, or the latest one without a date. */
    fun hot100(date: LocalDate?): WeeklyChart?
}

data class WeeklyChart(
    val week: Week,
    val chartTracks: List<Position>,
) {
    data class Week(
        val date: String,
    )

    data class Position(
        val rank: Int,
        val track: Track,
    )

    data class Track(
        val title: String,
        val artist: Artist,
    )

    data class Artist(
        val name: String,
    )
}

/** Uses the public API like every other client, so that all channels give the same answers and are counted alike. */
@Service
class HttpM14nApi(
    @Value("\${m14n.telegram.api-url}") url: String,
    @Value("\${firebase.web-api-key}") appKey: String,
) : M14nApi {
    private val restClient = RestClient.builder()
        .baseUrl(url)
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer $appKey")
        .defaultHeader("X-M14N-Client", "telegram")
        .build()

    override fun hot100(date: LocalDate?): WeeklyChart? =
        try {
            val dateFilter = date?.let { "?date=$it" }.orEmpty()
            restClient.get().uri("/v1/charts/$HOT_100_ID$dateFilter").retrieve().body(WeeklyChart::class.java)
        } catch (_: HttpClientErrorException.NotFound) {
            null
        }

    private companion object {
        const val HOT_100_ID = 1
    }
}
