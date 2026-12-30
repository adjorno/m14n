package com.ifochka.m14n.rest.notification.telegram

import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Tags
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.body
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

@Component
class TelegramFollowers(
    private val registry: MeterRegistry,
    @Value("\${m14n.telegram.url}") url: String,
    @Value("\${m14n.telegram.bot-token}") private val botToken: String,
    @Value("\${m14n.telegram.channel}") englishChannel: String,
    @Value("\${m14n.telegram.channel-ru}") russianChannel: String,
) {
    private val logger = LoggerFactory.getLogger(TelegramFollowers::class.java)
    private val restClient = RestClient.create(url)
    private val channels = mapOf("en" to englishChannel, "ru" to russianChannel).filterValues { it.isNotBlank() }
    private val followers = ConcurrentHashMap<String, AtomicLong>()

    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.HOURS)
    fun refresh() {
        if (botToken.isBlank()) return
        channels.forEach { (language, channel) -> count(channel)?.let { followersOf(language).set(it) } }
    }

    private fun followersOf(language: String) =
        followers.computeIfAbsent(language) {
            registry.gauge("m14n.telegram.followers", Tags.of("language", it), AtomicLong())
        }

    private fun count(channel: String): Long? =
        try {
            restClient.get()
                .uri("/bot{token}/getChatMemberCount?chat_id={channel}", botToken, channel)
                .retrieve()
                .body<MemberCount>()
                ?.result
        } catch (e: RestClientException) {
            // The message of the exception contains the address with the secret token.
            logger.warn("The followers could not be counted: {}", e.javaClass.simpleName)
            null
        }

    private data class MemberCount(
        val result: Long,
    )
}
