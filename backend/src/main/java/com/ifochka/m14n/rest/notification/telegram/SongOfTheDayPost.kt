package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import com.ifochka.m14n.rest.catalog.domain.TrackHistoryPort
import org.springframework.stereotype.Service

@Service
class SongOfTheDayPost(
    private val trackHistory: TrackHistoryPort,
    private val texts: TelegramTexts,
    private val channel: PublicChannel,
) {
    fun publish(track: TrackEntity) {
        val debut = trackHistory.getTrackHistory(track.id!!, ALL_CHARTS).values.flatMap { it.keys }.minOrNull()
        channel.post { locale ->
            listOfNotNull(
                texts.text(locale, "song-of-the-day"),
                "",
                track.toHtml(),
                debut?.let { texts.text(locale, "in-charts-since", texts.date(locale, it)) },
                "",
                texts.text(locale, "listen", track.youTubeSearch()),
            ).joinToString("\n")
        }
    }

    private companion object {
        const val ALL_CHARTS = 0L
    }
}
