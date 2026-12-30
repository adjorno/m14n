package com.ifochka.m14n.rest.discovery

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CachedForgottenSongCatalogTest {
    private var databaseWorks = true
    private val song = ForgottenSong(
        title = "Song",
        artist = "Artist",
        year = 1999,
        bestPlaceInGenre = 5,
        weeksInGenre = 20,
    )
    private val catalog = CachedForgottenSongCatalog(
        object : ForgottenSongCatalog {
            override fun genres() = answer(listOf("Rock", "Pop"))

            override fun songsOf(genre: String) = answer(listOf(song.copy(title = genre)))
        },
    )

    @Test
    fun `after loading, all genres are answered even when the database fails`() {
        catalog.refresh()
        databaseWorks = false

        assertThrows<IllegalStateException> { catalog.refresh() }

        assertEquals(listOf("Rock", "Pop"), catalog.genres())
        assertEquals(listOf("Rock", "Pop"), catalog.genres().flatMap { catalog.songsOf(it) }.map { it.title })
    }

    private fun <T> answer(value: T): T {
        check(databaseWorks) { "The database does not answer" }
        return value
    }
}
