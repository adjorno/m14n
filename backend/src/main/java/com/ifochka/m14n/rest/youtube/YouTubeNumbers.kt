package com.ifochka.m14n.rest.youtube

import com.ifochka.m14n.rest.usage.ProductUsage
import com.ifochka.m14n.rest.usage.UsageEvent
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClientException
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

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
            recordDay(LocalDate.now(ZoneOffset.UTC).minusDays(DAYS_UNTIL_COMPLETE))
        } catch (e: RestClientException) {
            // The message of the exception can contain parts of the answer, such as an access token.
            logger.warn("The numbers of YouTube could not be read: {}", e.javaClass.simpleName)
        }
    }

    private fun recordDay(day: LocalDate) {
        val noon = day.atTime(LocalTime.NOON).toInstant(ZoneOffset.UTC)

        fun send(
            name: String,
            details: Map<String, Any>,
        ) = usage.record(UsageEvent(name = name, channel = YOUTUBE, details = details, time = noon))

        channel.videosOn(day).forEach {
            send("video watched", it.numbers + mapOf("video" to it.id, "title" to it.title))
        }
        channel.sourcesOn(day).forEach { send("views by source", it.numbers + mapOf("source" to it.origin)) }
        channel.countriesOn(day).forEach { send("views by country", it.numbers + mapOf("country" to it.origin)) }
    }

    private companion object {
        const val YOUTUBE = "youtube"

        // YouTube needs up to three days until the numbers of a day are complete.
        const val DAYS_UNTIL_COMPLETE = 4L
    }
}
