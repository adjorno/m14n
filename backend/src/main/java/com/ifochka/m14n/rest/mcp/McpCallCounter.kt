package com.ifochka.m14n.rest.mcp

import com.ifochka.m14n.rest.usage.InternalUse
import com.ifochka.m14n.rest.usage.ProductUsage
import com.ifochka.m14n.rest.usage.UsageEvent
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import org.springframework.stereotype.Component

private const val YEARS_PER_DECADE = 10

@Component
class McpCallCounter(
    private val registry: MeterRegistry,
    private val usage: ProductUsage,
    private val internalUse: InternalUse,
) {
    fun <T> count(
        function: String,
        topic: Map<String, String> = emptyMap(),
        call: () -> List<T>,
    ): List<T> {
        val timer = Timer.start(registry)
        var result = "error"
        try {
            return call().also { result = if (it.isEmpty()) "empty" else "found" }
        } finally {
            timer.stop(registry.timer("m14n.mcp.calls", "function", function, "result", result))
            val details = topic + mapOf("function" to function, "result" to result)
            usage.record(
                UsageEvent(
                    name = "function used",
                    channel = "mcp",
                    details = details,
                    internal = internalUse.isCurrentRequest(),
                ),
            )
        }
    }

    // Callers can send anything, and every new value would become a metric of its own.
    fun topicOf(
        genre: String,
        fromYear: Int,
        knownGenres: List<String>,
    ): Map<String, String> {
        val knownGenre = knownGenres.find { it.equals(genre, ignoreCase = true) } ?: "unknown"
        val decade = if (fromYear in countedYears) "${fromYear / YEARS_PER_DECADE * YEARS_PER_DECADE}s" else "other"
        registry.counter("m14n.mcp.topics", "genre", knownGenre, "decade", decade).increment()
        return mapOf("genre" to knownGenre, "decade" to decade)
    }

    private companion object {
        val countedYears = 1950..2029
    }
}
