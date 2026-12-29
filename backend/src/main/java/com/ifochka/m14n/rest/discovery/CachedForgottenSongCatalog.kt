package com.ifochka.m14n.rest.discovery

import com.github.benmanes.caffeine.cache.Caffeine
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Component
import java.time.Duration

// The songs change only with new charts, so the number of requests does not matter for the database.
@Primary
@Component
class CachedForgottenSongCatalog(
    @Qualifier("databaseForgottenSongCatalog") source: ForgottenSongCatalog,
) : ForgottenSongCatalog {
    private val songs = Caffeine
        .newBuilder()
        .expireAfterWrite(Duration.ofHours(6))
        .build<Genre, List<ForgottenSong>>(source::songsOf)

    override fun songsOf(genre: Genre): List<ForgottenSong> = songs.get(genre)
}
