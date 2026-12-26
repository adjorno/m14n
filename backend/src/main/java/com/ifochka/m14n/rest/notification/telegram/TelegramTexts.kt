package com.ifochka.m14n.rest.notification.telegram

import org.springframework.context.MessageSource
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Service
class TelegramTexts(
    private val messageSource: MessageSource,
) {
    fun text(
        locale: Locale,
        name: String,
        vararg values: Any,
    ): String = messageSource.getMessage(name, values, locale)

    fun date(
        locale: Locale,
        date: String,
    ): String = LocalDate.parse(date).format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))
}
