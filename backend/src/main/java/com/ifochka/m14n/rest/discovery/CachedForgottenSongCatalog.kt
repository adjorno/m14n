package com.ifochka.m14n.rest.discovery

import com.github.benmanes.caffeine.cache.Caffeine
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Component
import java.time.Duration

private val LIFETIME = Duration.ofHours(6)

// The songs change only with new charts, so the number of requests does not matter for the database.
@Primary
@Component
class CachedForgottenSongCatalog(
    @Qualifier("databaseForgottenSongCatalog") private val source: ForgottenSongCatalog,
) : ForgottenSongCatalog {
    private val genres = cache<Unit, List<String>> { source.genres() }
    private val songs = cache<String, List<ForgottenSong>> { source.songsOf(it) }

    override fun genres(): List<String> = genres.get(Unit)

    override fun songsOf(genre: String): List<ForgottenSong> = songs.get(genre)

    private fun <K : Any, V : Any> cache(load: (K) -> V) =
        Caffeine.newBuilder().expireAfterWrite(LIFETIME).build<K, V>(load)
}
