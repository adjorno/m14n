package com.ifochka.m14n.rest.notification.telegram

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException

@Service
class TelegramChannel(
    @Value("\${m14n.telegram.url}") url: String,
    @Value("\${m14n.telegram.bot-token}") private val botToken: String,
    @Value("\${m14n.telegram.channel}") private val channel: String,
) : PublicChannel {
    private val logger = LoggerFactory.getLogger(TelegramChannel::class.java)
    private val restClient = RestClient.create(url)

    override fun post(text: String) {
        if (botToken.isBlank() || channel.isBlank()) {
            logger.info("Telegram is not configured, nothing was posted")
            return
        }
        try {
            restClient.post()
                .uri("/bot{token}/sendMessage", botToken)
                .body(mapOf("chat_id" to channel, "text" to text))
                .retrieve()
                .toBodilessEntity()
            logger.info("Posted to Telegram")
        } catch (e: RestClientResponseException) {
            logger.error("Telegram refused the post: {}", e.responseBodyAsString)
        } catch (e: RestClientException) {
            // The message of the exception contains the address with the secret token.
            logger.error("Telegram could not be reached: {}", e.javaClass.simpleName)
        }
    }
}
