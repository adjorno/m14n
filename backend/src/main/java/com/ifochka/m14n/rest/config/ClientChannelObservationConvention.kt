package com.ifochka.m14n.rest.config

import io.micrometer.common.KeyValues
import org.springframework.http.server.observation.DefaultServerRequestObservationConvention
import org.springframework.http.server.observation.ServerRequestObservationContext
import org.springframework.stereotype.Component

@Component
class ClientChannelObservationConvention : DefaultServerRequestObservationConvention() {
    override fun getLowCardinalityKeyValues(context: ServerRequestObservationContext): KeyValues {
        val client = context.carrier?.getHeader(CLIENT_HEADER)?.lowercase()
        // The header can contain anything, and every new value would become a metric of its own.
        val channel = client?.takeIf { it in KNOWN_CHANNELS } ?: UNKNOWN_CHANNEL
        return super.getLowCardinalityKeyValues(context).and("channel", channel)
    }

    private companion object {
        const val CLIENT_HEADER = "X-M14N-Client"
        const val UNKNOWN_CHANNEL = "unknown"
        val KNOWN_CHANNELS = setOf("web", "android", "ios", "desktop")
    }
}
