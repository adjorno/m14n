package com.ifochka.m14n.rest.discovery

import org.springframework.stereotype.Service
import kotlin.math.ln
import kotlin.random.Random

@Service
class ForgottenSongPicker(
    private val catalog: ForgottenSongCatalog,
) {
    fun genres(): List<String> = catalog.genres()

    // Only a known genre reaches the database. Different songs each time. Songs that stayed longer have a better chance.
    fun pick(
        genre: String,
        years: IntRange,
        size: Int,
    ): List<ForgottenSong> {
        val knownGenre = genres().find { it.equals(genre, ignoreCase = true) }
        requireNotNull(knownGenre) { "Unknown genre. Choose one of these: ${genres().joinToString()}" }
        return catalog
            .songsOf(knownGenre)
            .filter { it.year in years }
            .map { song -> song to ln(1 - Random.nextDouble()) / song.weeksInGenre }
            .sortedByDescending { (_, chance) -> chance }
            .map { (song, _) -> song }
            .distinctBy { it.artist }
            .take(size)
    }
}
