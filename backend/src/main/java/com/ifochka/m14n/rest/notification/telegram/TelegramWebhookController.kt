package com.ifochka.m14n.rest.notification.telegram

import com.fasterxml.jackson.annotation.JsonProperty
import com.ifochka.m14n.rest.usage.InternalUse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController

@RestController
class TelegramWebhookController(
    private val webhook: TelegramWebhook,
    private val bot: TelegramBot,
    private val usage: TelegramUsage,
    private val internalUse: InternalUse,
) {
    private val logger = LoggerFactory.getLogger(TelegramWebhookController::class.java)

    @PostMapping("/telegram/webhook")
    fun receive(
        @RequestHeader("X-Telegram-Bot-Api-Secret-Token", required = false) secret: String?,
        @RequestBody update: TelegramUpdate,
    ): ResponseEntity<TelegramReply> {
        if (!webhook.isFromTelegram(secret)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build()
        return ResponseEntity.ok(update.message?.takeIf { it.chat.type == "private" }?.let(::reply))
    }

    private fun reply(message: TelegramMessage) =
        message.text?.let {
            usage.countMessage(it, internal = internalUse.isBy(message.from?.username, message.from?.id?.toString()))
            TelegramReply(message.chat.id, bot.answer(it, message.from?.languageCode))
        }

    // Telegram sends a message again and again until it is accepted, which would hold up all other messages.
    @ExceptionHandler(Exception::class)
    fun accept(e: Exception): ResponseEntity<Unit> {
        logger.error("A Telegram message could not be answered: {}", e.javaClass.simpleName)
        return ResponseEntity.ok().build()
    }
}

data class TelegramUpdate(
    val message: TelegramMessage?,
)

data class TelegramMessage(
    val chat: TelegramChat,
    val from: TelegramUser?,
    val text: String?,
)

data class TelegramChat(
    val id: Long,
    val type: String,
)

data class TelegramUser(
    val id: Long?,
    val username: String?,
    @param:JsonProperty("language_code") val languageCode: String?,
)

data class TelegramReply(
    @get:JsonProperty("chat_id") val chatId: Long,
    val text: String,
    val method: String = "sendMessage",
)
