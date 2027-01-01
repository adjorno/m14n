package com.ifochka.m14n.rest.usage

import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

@Component
class PostHogProductUsage(
    @Value("\${m14n.posthog.url}") url: String,
    @param:Value("\${m14n.posthog.project-token}") private val projectToken: String,
) : ProductUsage {
    private val logger = LoggerFactory.getLogger(PostHogProductUsage::class.java)
    private val restClient = RestClient
        .builder()
        .baseUrl(url)
        .requestFactory(
            SimpleClientHttpRequestFactory().apply {
                setConnectTimeout(TIMEOUT)
                setReadTimeout(TIMEOUT)
            },
        ).build()

    // Nobody waits for PostHog. If it is too slow, events are lost instead of filling the memory.
    private val sender = ThreadPoolExecutor(
        1,
        1,
        0,
        TimeUnit.SECONDS,
        ArrayBlockingQueue(MAX_WAITING_EVENTS),
        ThreadPoolExecutor.DiscardPolicy(),
    )

    override fun record(event: UsageEvent) {
        if (projectToken.isBlank()) return
        val time = Instant.now().toString()
        sender.execute { send(event, time) }
    }

    private fun send(
        event: UsageEvent,
        time: String,
    ) {
        val anonymous = mapOf("\$process_person_profile" to false, "\$geoip_disable" to true)
        val body = mapOf(
            "api_key" to projectToken,
            "event" to event.name,
            // A new ID each time, so that nobody can be recognized.
            "distinct_id" to UUID.randomUUID().toString(),
            "timestamp" to time,
            "properties" to
                event.details + anonymous + mapOf("channel" to event.channel, "internal" to event.internal),
        )
        try {
            restClient.post().uri("/i/v0/e/").body(body).retrieve().toBodilessEntity()
        } catch (e: RestClientException) {
            logger.warn("An event could not be sent to PostHog: {}", e.javaClass.simpleName)
        }
    }

    @PreDestroy
    fun stop() {
        sender.shutdown()
        sender.awaitTermination(TIMEOUT.toSeconds(), TimeUnit.SECONDS)
    }

    private companion object {
        const val MAX_WAITING_EVENTS = 1000
        val TIMEOUT: Duration = Duration.ofSeconds(5)
    }
}
