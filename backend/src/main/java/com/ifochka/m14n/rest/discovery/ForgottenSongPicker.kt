package com.ifochka.m14n.rest.discovery

import org.springframework.stereotype.Service
import kotlin.math.ln
import kotlin.random.Random

@Service
class ForgottenSongPicker(
    private val catalog: ForgottenSongCatalog,
) {
    // Different songs each time. Songs that stayed longer have a better chance.
    fun pick(
        genre: Genre,
        years: IntRange,
        size: Int,
    ): List<ForgottenSong> =
        catalog
            .songsOf(genre)
            .filter { it.year in years }
            .map { song -> song to ln(1 - Random.nextDouble()) / song.weeksInGenre }
            .sortedByDescending { (_, chance) -> chance }
            .map { (song, _) -> song }
            .distinctBy { it.artist }
            .take(size)
}
