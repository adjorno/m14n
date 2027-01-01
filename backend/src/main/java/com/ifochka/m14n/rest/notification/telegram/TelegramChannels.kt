package com.ifochka.m14n.rest.notification.telegram

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Locale

@Component
class TelegramChannels(
    @Value("\${m14n.telegram.channel}") englishChannel: String,
    @Value("\${m14n.telegram.channel-ru}") russianChannel: String,
    @Value("\${m14n.telegram.channel-ua}") ukrainianChannel: String,
) {
    val byLanguage: Map<Locale, String> = mapOf(
        Locale.ENGLISH to englishChannel,
        RUSSIAN to russianChannel,
        Locale.of("uk") to ukrainianChannel,
    ).filterValues { it.isNotBlank() }
}
