package com.ifochka.m14n.rest.youtube

import com.fasterxml.jackson.annotation.JsonProperty
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import java.time.Duration
import java.time.LocalDate

@Component
class GoogleYouTubeChannel(
    @param:Value("\${m14n.youtube.token-url}") private val tokenUrl: String,
    @param:Value("\${m14n.youtube.data-url}") private val dataUrl: String,
    @param:Value("\${m14n.youtube.analytics-url}") private val analyticsUrl: String,
    @param:Value("\${m14n.youtube.client-id}") private val clientId: String,
    @param:Value("\${m14n.youtube.client-secret}") private val clientSecret: String,
    @param:Value("\${m14n.youtube.refresh-token}") private val refreshToken: String,
) : YouTubeChannel {
    private val restClient = RestClient
        .builder()
        .requestFactory(
            SimpleClientHttpRequestFactory().apply {
                setConnectTimeout(TIMEOUT)
                setReadTimeout(TIMEOUT)
            },
        ).build()

    override fun subscribers(): Long? =
        get<Channels>("$dataUrl/channels?part=statistics&mine=true")
            ?.items
            ?.firstOrNull()
            ?.statistics
            ?.subscriberCount

    override fun videosOn(day: LocalDate): List<VideoDay> {
        val videos = report(day = day, dimension = VIDEO, metrics = "$VIEWS,$REACTIONS")
        if (videos.isEmpty()) return emptyList()
        val titles = titles(videos.map { it.getValue(VIDEO).toString() })
        return videos.map { video ->
            val id = video.getValue(VIDEO).toString()
            VideoDay(id = id, title = titles[id] ?: id, numbers = video - VIDEO)
        }
    }

    override fun sourcesOn(day: LocalDate): List<ViewsFrom> = viewsBy("insightTrafficSourceType", day)

    override fun countriesOn(day: LocalDate): List<ViewsFrom> = viewsBy("country", day)

    private fun viewsBy(
        dimension: String,
        day: LocalDate,
    ): List<ViewsFrom> =
        report(day = day, dimension = dimension, metrics = VIEWS).map {
            ViewsFrom(origin = it.getValue(dimension).toString(), numbers = it - dimension)
        }

    private fun report(
        day: LocalDate,
        dimension: String,
        metrics: String,
    ): List<Map<String, Any>> {
        val report = get<Report>(
            "$analyticsUrl/reports?ids={channel}&startDate={day}&endDate={day}&dimensions={dimension}" +
                "&metrics={metrics}&sort=-views&maxResults=$MAX_ROWS",
            mapOf("channel" to "channel==MINE", "day" to day, "dimension" to dimension, "metrics" to metrics),
        )
        val names = report?.columnHeaders.orEmpty().map { it.name }
        return report?.rows.orEmpty().map { names.zip(it).toMap() }
    }

    private fun titles(ids: List<String>): Map<String, String> =
        get<Videos>("$dataUrl/videos?part=snippet&id={ids}", mapOf("ids" to ids.joinToString(",")))
            ?.items
            .orEmpty()
            .associate { it.id to it.snippet.title }

    private inline fun <reified T : Any> get(
        url: String,
        values: Map<String, Any> = emptyMap(),
    ): T? =
        restClient
            .get()
            .uri(url, values)
            .headers { it.setBearerAuth(accessToken()) }
            .retrieve()
            .body<T>()

    private fun accessToken(): String {
        val form = LinkedMultiValueMap<String, String>()
        form.add("client_id", clientId)
        form.add("client_secret", clientSecret)
        form.add("refresh_token", refreshToken)
        form.add("grant_type", "refresh_token")
        val token = restClient
            .post()
            .uri(tokenUrl)
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(form)
            .retrieve()
            .body<Token>()
        return checkNotNull(token).accessToken
    }

    private data class Token(
        @param:JsonProperty("access_token") val accessToken: String,
    )

    private data class Channels(
        val items: List<Channel>?,
    )

    private data class Channel(
        val statistics: Statistics,
    )

    private data class Statistics(
        val subscriberCount: Long,
    )

    private data class Videos(
        val items: List<Video>?,
    )

    private data class Video(
        val id: String,
        val snippet: Snippet,
    )

    private data class Snippet(
        val title: String,
    )

    private data class Report(
        val columnHeaders: List<Column>?,
        val rows: List<List<Any>>?,
    )

    private data class Column(
        val name: String,
    )

    private companion object {
        const val VIDEO = "video"

        // A view of a Short counts as soon as it starts. Engaged views leave out everyone who swiped it away.
        const val VIEWS = "views,engagedViews,averageViewPercentage,estimatedMinutesWatched"
        const val REACTIONS = "likes,comments,shares,subscribersGained"

        // YouTube answers with the titles of at most 50 videos.
        const val MAX_ROWS = 50
        val TIMEOUT: Duration = Duration.ofSeconds(10)
    }
}
