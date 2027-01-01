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

@Component
class GoogleYouTubeChannel(
    @param:Value("\${m14n.youtube.token-url}") private val tokenUrl: String,
    @param:Value("\${m14n.youtube.data-url}") private val dataUrl: String,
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
        restClient
            .get()
            .uri("$dataUrl/channels?part=statistics&mine=true")
            .headers { it.setBearerAuth(accessToken()) }
            .retrieve()
            .body<Channels>()
            ?.items
            ?.firstOrNull()
            ?.statistics
            ?.subscriberCount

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

    private companion object {
        val TIMEOUT: Duration = Duration.ofSeconds(10)
    }
}
