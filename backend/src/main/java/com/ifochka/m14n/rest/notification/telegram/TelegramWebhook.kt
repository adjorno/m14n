package com.ifochka.m14n.rest.notification.telegram

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException
import java.security.MessageDigest
import java.util.HexFormat

/** Tells Telegram where to send the messages for the bot, and recognizes messages that really come from Telegram. */
@Service
class TelegramWebhook(
    @Value("\${m14n.telegram.url}") url: String,
    @Value("\${m14n.telegram.bot-token}") private val botToken: String,
    @Value("\${m14n.telegram.webhook-url}") private val webhookUrl: String,
) {
    private val logger = LoggerFactory.getLogger(TelegramWebhook::class.java)
    private val restClient = RestClient.create(url)
    private val isConfigured = botToken.isNotBlank() && webhookUrl.isNotBlank()

    // Derived from the bot token, so that no second secret has to be set up.
    private val secret = HexFormat.of().formatHex(
        MessageDigest.getInstance("SHA-256").digest("webhook:$botToken".toByteArray()),
    )

    fun isFromTelegram(receivedSecret: String?) =
        isConfigured && MessageDigest.isEqual(secret.toByteArray(), receivedSecret.orEmpty().toByteArray())

    @EventListener(ApplicationReadyEvent::class)
    fun register() {
        if (!isConfigured) return
        val settings = mapOf(
            "url" to webhookUrl,
            "secret_token" to secret,
            "allowed_updates" to listOf("message"),
            "max_connections" to MAX_CONNECTIONS,
        )
        try {
            restClient.post().uri("/bot{token}/setWebhook", botToken).body(settings).retrieve().toBodilessEntity()
            logger.info("The Telegram bot receives messages")
        } catch (e: RestClientResponseException) {
            logger.error("Telegram refused the webhook: {}", e.responseBodyAsString)
        } catch (e: RestClientException) {
            // The message of the exception contains the address with the secret token.
            logger.error("Telegram could not be reached: {}", e.javaClass.simpleName)
        }
    }

    private companion object {
        const val MAX_CONNECTIONS = 5
    }
}
