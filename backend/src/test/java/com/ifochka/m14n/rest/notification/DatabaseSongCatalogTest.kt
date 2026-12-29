package com.ifochka.m14n.rest.notification

import com.ifochka.m14n.rest.catalog.domain.ArtistDuplicateResolver
import com.ifochka.m14n.rest.catalog.domain.ArtistEntity
import com.ifochka.m14n.rest.catalog.domain.ArtistRepository
import com.ifochka.m14n.rest.catalog.domain.TrackDuplicateResolver
import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import com.ifochka.m14n.rest.catalog.domain.TrackRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class DatabaseSongCatalogTest {
    private val cream = ArtistEntity(id = 1, name = "Cream")
    private val song = TrackEntity(id = 1, title = "White Room", artist = cream, artistName = cream.name)
    private val artists = mock(ArtistRepository::class.java).also {
        `when`(it.findByName("Cream")).thenReturn(cream)
    }
    private val tracks = mock(TrackRepository::class.java).also {
        `when`(it.findFirstByTitleIgnoreCaseAndArtistOrderById("white room", cream)).thenReturn(song)
    }
    private val catalog = DatabaseSongCatalog(
        artistRepository = artists,
        trackRepository = tracks,
        artistDuplicateResolver = mock(ArtistDuplicateResolver::class.java),
        trackDuplicateResolver = mock(TrackDuplicateResolver::class.java),
    )

    @Test
    fun `a title in other upper and lower case is the same song`() {
        assertEquals(song, catalog.findByOtherName(ChartSongName(title = "white room", artistName = "Cream")))
    }

    @Test
    fun `an artist in other upper and lower case is a different artist`() {
        assertNull(catalog.findByOtherName(ChartSongName(title = "white room", artistName = "CREAM")))
    }
}
