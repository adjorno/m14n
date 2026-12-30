package com.ifochka.m14n.rest.discovery

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ForgottenSongPickerTest {
    private val songs = (1..1000).map { number ->
        ForgottenSong(
            title = "Song $number",
            artist = "Artist ${number % 400}",
            year = 1980 + number % 40,
            bestPlaceInGenre = 5,
            weeksInGenre = 10 + number % 30,
        )
    }
    private val picker = ForgottenSongPicker(
        object : ForgottenSongCatalog {
            override fun genres() = listOf("Rock")

            override fun songsOf(genre: String) = songs
        },
    )

    @Test
    fun `all songs are from the requested years and every artist appears once`() {
        repeat(50) {
            val picked = picker.pick(genre = "rock", years = 1998..2003, size = 30)

            assertEquals(30, picked.size)
            assertTrue(picked.all { it.year in 1998..2003 })
            assertEquals(30, picked.distinctBy { it.artist }.size)
        }
    }

    @Test
    fun `the same question brings different songs`() {
        val first = picker.pick(genre = "rock", years = 1980..2019, size = 10)
        val second = picker.pick(genre = "rock", years = 1980..2019, size = 10)

        assertNotEquals(first, second)
    }

    @Test
    fun `an unknown genre is refused with the names of the known ones`() {
        val error = assertThrows<IllegalArgumentException> {
            picker.pick(genre = "Polka", years = 1998..2003, size = 10)
        }

        assertTrue(error.message!!.contains("Rock"))
    }

    @Test
    fun `years without songs bring an empty list`() {
        assertEquals(emptyList<ForgottenSong>(), picker.pick(genre = "rock", years = 1900..1950, size = 10))
    }
}
