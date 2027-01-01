package com.ifochka.m14n.rest.usage

import java.time.Instant

/** Remembers what people do with M14N. What we want to know is in docs/OBSERVABILITY.md. */
interface ProductUsage {
    fun record(event: UsageEvent)
}

/** Never contains text that someone wrote, or anything that says who it was. */
data class UsageEvent(
    val name: String,
    val channel: String,
    val details: Map<String, Any> = emptyMap(),
    val internal: Boolean = false,
    val time: Instant = Instant.now(),
)
