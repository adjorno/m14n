package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.rest.catalog.domain.Track
import com.ifochka.m14n.rest.catalog.domain.TrackHistoryPort
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Service
class SongOfTheDayPost(
    private val trackHistory: TrackHistoryPort,
    private val channel: PublicChannel,
) {
    fun publish(track: Track) {
        val debut = trackHistory.getTrackHistory(track.id!!, ALL_CHARTS).values.flatMap { it.keys }.minOrNull()
        val lines = listOfNotNull(
            "🎵 Song of the day",
            "",
            track.toString(),
            debut?.let { "In the charts since ${LocalDate.parse(it).format(DATE_FORMAT)}" },
        )
        channel.post(lines.joinToString("\n"))
    }

    private companion object {
        const val ALL_CHARTS = 0L
        val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)
    }
}
