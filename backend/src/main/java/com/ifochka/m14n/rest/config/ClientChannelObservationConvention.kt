package com.ifochka.m14n.rest.config

import io.micrometer.common.KeyValues
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.server.observation.DefaultServerRequestObservationConvention
import org.springframework.http.server.observation.ServerRequestObservationContext
import org.springframework.stereotype.Component

@Component
class ClientChannelObservationConvention(
    @param:Value("\${m14n.client-channels}") private val knownChannels: Set<String>,
) : DefaultServerRequestObservationConvention() {
    override fun getLowCardinalityKeyValues(context: ServerRequestObservationContext): KeyValues {
        val client = context.carrier?.getHeader(CLIENT_HEADER)?.lowercase()
        // The header can contain anything, and every new value would become a metric of its own.
        val channel = when {
            context.carrier?.requestURI == TELEGRAM_PATH -> TELEGRAM_CHANNEL
            client in knownChannels -> client!!
            else -> UNKNOWN_CHANNEL
        }
        return super.getLowCardinalityKeyValues(context).and("channel", channel)
    }

    private companion object {
        const val CLIENT_HEADER = "X-M14N-Client"
        const val UNKNOWN_CHANNEL = "unknown"
        const val TELEGRAM_CHANNEL = "telegram"
        const val TELEGRAM_PATH = "/telegram/webhook"
    }
}
