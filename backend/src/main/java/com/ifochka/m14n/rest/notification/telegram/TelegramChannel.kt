package com.ifochka.m14n.rest.notification.telegram

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException
import java.util.Locale

@Service
class TelegramChannel(
    @Value("\${m14n.telegram.url}") url: String,
    @Value("\${m14n.telegram.bot-token}") private val botToken: String,
    @Value("\${m14n.telegram.channel}") englishChannel: String,
    @Value("\${m14n.telegram.channel-ru}") russianChannel: String,
) : PublicChannel {
    private val logger = LoggerFactory.getLogger(TelegramChannel::class.java)
    private val restClient = RestClient.create(url)
    private val channels = mapOf(Locale.ENGLISH to englishChannel, RUSSIAN to russianChannel)
        .filterValues { it.isNotBlank() }

    override fun post(write: (Locale) -> String) {
        if (botToken.isBlank() || channels.isEmpty()) {
            logger.info("Telegram is not configured, nothing was posted")
            return
        }
        channels.forEach { (locale, channel) -> send(channel, write(locale)) }
    }

    private fun send(
        channel: String,
        text: String,
    ) {
        try {
            restClient.post()
                .uri("/bot{token}/sendMessage", botToken)
                .body(
                    mapOf(
                        "chat_id" to channel,
                        "text" to text,
                        "parse_mode" to "HTML",
                        "link_preview_options" to mapOf("is_disabled" to true),
                    ),
                )
                .retrieve()
                .toBodilessEntity()
            logger.info("Posted to {}", channel)
        } catch (e: RestClientResponseException) {
            logger.error("Telegram refused the post to {}: {}", channel, e.responseBodyAsString)
        } catch (e: RestClientException) {
            // The message of the exception contains the address with the secret token.
            logger.error("Telegram could not be reached: {}", e.javaClass.simpleName)
        }
    }
}
