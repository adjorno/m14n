package com.ifochka.m14n.rest.mcp

import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import org.springframework.stereotype.Component

private const val YEARS_PER_DECADE = 10

@Component
class McpCallCounter(
    private val registry: MeterRegistry,
) {
    fun <T> count(
        function: String,
        call: () -> List<T>,
    ): List<T> {
        val timer = Timer.start(registry)
        var result = "error"
        try {
            return call().also { result = if (it.isEmpty()) "empty" else "found" }
        } finally {
            timer.stop(registry.timer("m14n.mcp.calls", "function", function, "result", result))
        }
    }

    // Callers can send anything, and every new value would become a metric of its own.
    fun countTopic(
        genre: String,
        fromYear: Int,
        knownGenres: List<String>,
    ) {
        val knownGenre = knownGenres.find { it.equals(genre, ignoreCase = true) } ?: "unknown"
        val decade = if (fromYear in countedYears) "${fromYear / YEARS_PER_DECADE * YEARS_PER_DECADE}s" else "other"
        registry.counter("m14n.mcp.topics", "genre", knownGenre, "decade", decade).increment()
    }

    private companion object {
        val countedYears = 1950..2029
    }
}
