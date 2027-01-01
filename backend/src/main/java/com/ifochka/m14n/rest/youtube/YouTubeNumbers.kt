package com.ifochka.m14n.rest.youtube

import com.ifochka.m14n.rest.usage.ProductUsage
import com.ifochka.m14n.rest.usage.UsageEvent
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClientException

@Component
class YouTubeNumbers(
    private val usage: ProductUsage,
    private val channel: YouTubeChannel,
    @param:Value("\${m14n.youtube.refresh-token}") private val refreshToken: String,
) {
    private val logger = LoggerFactory.getLogger(YouTubeNumbers::class.java)

    @Scheduled(cron = "\${m14n.daily-totals.cron}", zone = "UTC")
    fun record() {
        if (refreshToken.isBlank()) return
        try {
            channel.subscribers()?.let {
                usage.record(
                    UsageEvent(name = "followers counted", channel = YOUTUBE, details = mapOf("followers" to it)),
                )
            }
        } catch (e: RestClientException) {
            // The message of the exception can contain parts of the answer, such as an access token.
            logger.warn("The numbers of YouTube could not be read: {}", e.javaClass.simpleName)
        }
    }

    private companion object {
        const val YOUTUBE = "youtube"
    }
}
