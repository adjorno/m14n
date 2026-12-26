package com.ifochka.m14n.rest.notification.telegram

import java.time.DateTimeException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.ResolverStyle
import java.util.Locale

val RUSSIAN: Locale = Locale.of("ru")

/** The language is only known when the month is written as a word. */
data class RequestedDate(
    val date: LocalDate,
    val language: Locale?,
) {
    companion object {
        private val ORDINAL = Regex("(?<=\\d)(st|nd|rd|th)\\b", RegexOption.IGNORE_CASE)
        private val YEAR_WORD = Regex("\\s*(года|год|г\\.?)$", RegexOption.IGNORE_CASE)
        private val SEPARATORS = Regex("[\\s,]+")

        private val FORMATS = listOf(
            format("uuuu-M-d") to null,
            format("d.M.uuuu") to null,
            format("d/M/uuuu") to null,
            format("d MMMM uuuu") to Locale.ENGLISH,
            format("d MMM uuuu") to Locale.ENGLISH,
            format("MMMM d uuuu") to Locale.ENGLISH,
            format("MMM d uuuu") to Locale.ENGLISH,
            format("d MMMM uuuu", RUSSIAN) to RUSSIAN,
        )

        fun from(text: String): RequestedDate? {
            val cleaned = text.trim().replace(ORDINAL, "").replace(YEAR_WORD, "").replace(SEPARATORS, " ")
            return FORMATS.firstNotNullOfOrNull { (format, language) ->
                parse(cleaned, format)?.let { RequestedDate(it, language) }
            }
        }

        private fun parse(
            text: String,
            format: DateTimeFormatter,
        ) = try {
            LocalDate.parse(text, format)
        } catch (_: DateTimeException) {
            null
        }

        private fun format(
            pattern: String,
            locale: Locale = Locale.ENGLISH,
        ) = DateTimeFormatterBuilder()
            .parseCaseInsensitive()
            .appendPattern(pattern)
            .toFormatter(locale)
            .withResolverStyle(ResolverStyle.STRICT)
    }
}
