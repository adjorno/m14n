package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.rest.usage.ProductUsage
import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock

class TelegramUsageTest {
    private val registry = SimpleMeterRegistry()
    private val usage = TelegramUsage(
        registry = registry,
        usage = mock(ProductUsage::class.java),
        knownSources = setOf("blog"),
    )

    @Test
    fun `starts are counted with the link they came from`() {
        assertEquals("start" to "none", counted("/start"))
        assertEquals("start" to "blog", counted("/start blog"))
    }

    @Test
    fun `only the kind of a message is counted, never its text`() {
        assertEquals("date" to "none", counted("15 July 1990"))
        assertEquals("not-understood" to "none", counted("my private text"))
        assertEquals("start" to "unknown", counted("/start my-private-text"))
    }

    private fun counted(text: String): Pair<String?, String?> {
        registry.clear()
        usage.countMessage(text)
        return registry.get("m14n.telegram.messages").counter().id.let { it.getTag("kind") to it.getTag("source") }
    }
}
