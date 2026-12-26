package com.ifochka.m14n.rest.notification.telegram

import io.micrometer.core.instrument.MeterRegistry
import org.springframework.stereotype.Service
import java.util.Locale

enum class BotRequest {
    START,
    DATE,
    DATE_IN_FUTURE,
    DATE_BEFORE_CHARTS,
    NOT_UNDERSTOOD,
}

/** Counts what people ask for. Who they are and what they write is never recorded. */
@Service
class BotRequestCounter(
    registry: MeterRegistry,
) {
    // All counters start at zero. Otherwise the first request of each kind would not be visible as an increase.
    private val counters = BotRequest.entries.associateWith { request ->
        listOf(Locale.ENGLISH, RUSSIAN).associateWith { language ->
            registry.counter(
                "telegram.bot.requests",
                "channel",
                "telegram",
                "request",
                request.name.lowercase(),
                "language",
                language.language,
            )
        }
    }

    fun count(
        request: BotRequest,
        language: Locale,
    ) {
        counters[request]?.get(language)?.increment()
    }
}
