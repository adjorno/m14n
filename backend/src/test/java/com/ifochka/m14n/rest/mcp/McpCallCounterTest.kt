package com.ifochka.m14n.rest.mcp

import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class McpCallCounterTest {
    private val registry = SimpleMeterRegistry()
    private val counter = McpCallCounter(registry)

    @Test
    fun `a call is counted as found, empty or error`() {
        counter.count("songs") { listOf("White Room") }
        counter.count("songs") { emptyList<String>() }
        assertThrows(IllegalArgumentException::class.java) {
            counter.count<String>("songs") { throw IllegalArgumentException() }
        }

        val calls = listOf("found", "empty", "error").map {
            registry.get("m14n.mcp.calls").tags("function", "songs", "result", it).timer().count()
        }
        assertEquals(listOf(1L, 1L, 1L), calls)
    }

    @Test
    fun `text of the caller never becomes a metric`() {
        counter.countTopic(genre = "rock", fromYear = 1998, knownGenres = listOf("Rock"))
        counter.countTopic(genre = "my private text", fromYear = -7, knownGenres = listOf("Rock"))

        val topics = registry.find("m14n.mcp.topics").counters().map { it.id.getTag("genre") to it.id.getTag("decade") }
        assertEquals(setOf("Rock" to "1990s", "unknown" to "other"), topics.toSet())
    }
}
