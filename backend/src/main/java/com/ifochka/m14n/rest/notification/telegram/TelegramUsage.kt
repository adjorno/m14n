package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.rest.usage.ProductUsage
import com.ifochka.m14n.rest.usage.UsageEvent
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

/** Counts only the kind of a message, never its text, its date or who sent it. */
@Component
class TelegramUsage(
    private val registry: MeterRegistry,
    private val usage: ProductUsage,
    @param:Value("\${m14n.traffic-sources}") private val knownSources: Set<String>,
) {
    fun countMessage(
        text: String,
        internal: Boolean = false,
    ) {
        val kind = when {
            text.startsWith(START) -> "start"
            RequestedDate.from(text) != null -> "date"
            else -> "not-understood"
        }
        registry.counter("m14n.telegram.messages", "kind", kind, "source", sourceOf(text)).increment()
        val name = if (kind == "start") "bot started" else "question asked"
        val details = mapOf("kind" to kind, "source" to sourceOf(text))
        usage.record(UsageEvent(name = name, channel = "telegram", details = details, internal = internal))
    }

    // A link such as t.me/M14N_Bot?start=blog arrives as "/start blog". Anyone can write anything there.
    private fun sourceOf(text: String): String {
        val source = text.takeIf { it.startsWith(START) }?.removePrefix(START)?.trim()?.lowercase()
        return when {
            source.isNullOrEmpty() -> "none"
            source in knownSources -> source
            else -> "unknown"
        }
    }

    private companion object {
        const val START = "/start"
    }
}
