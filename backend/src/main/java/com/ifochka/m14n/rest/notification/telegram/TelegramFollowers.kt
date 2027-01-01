package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.rest.usage.ProductUsage
import com.ifochka.m14n.rest.usage.UsageEvent
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.body

@Component
class TelegramFollowers(
    private val usage: ProductUsage,
    @Value("\${m14n.telegram.url}") url: String,
    @Value("\${m14n.telegram.bot-token}") private val botToken: String,
    @Value("\${m14n.telegram.channel}") englishChannel: String,
    @Value("\${m14n.telegram.channel-ru}") russianChannel: String,
) {
    private val logger = LoggerFactory.getLogger(TelegramFollowers::class.java)
    private val restClient = RestClient.create(url)
    private val channels = mapOf("en" to englishChannel, "ru" to russianChannel).filterValues { it.isNotBlank() }

    @Scheduled(cron = "\${m14n.daily-totals.cron}", zone = "UTC")
    fun record() {
        if (botToken.isBlank()) return
        channels.forEach { (language, channel) ->
            val followers = count(channel) ?: return@forEach
            val details = mapOf("language" to language, "followers" to followers)
            usage.record(UsageEvent(name = "followers counted", channel = "telegram", details = details))
        }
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
