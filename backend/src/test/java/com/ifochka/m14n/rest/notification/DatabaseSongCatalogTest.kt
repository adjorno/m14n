package com.ifochka.m14n.rest.notification

import com.ifochka.m14n.rest.catalog.domain.ArtistDuplicateResolver
import com.ifochka.m14n.rest.catalog.domain.ArtistEntity
import com.ifochka.m14n.rest.catalog.domain.ArtistRelation
import com.ifochka.m14n.rest.catalog.domain.ArtistRelationRepository
import com.ifochka.m14n.rest.catalog.domain.ArtistRepository
import com.ifochka.m14n.rest.catalog.domain.TrackDuplicateResolver
import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import com.ifochka.m14n.rest.catalog.domain.TrackRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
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
    private val relations = mock(ArtistRelationRepository::class.java)
    private val catalog = DatabaseSongCatalog(
        artistRepository = artists,
        trackRepository = tracks,
        artistDuplicateResolver = mock(ArtistDuplicateResolver::class.java),
        trackDuplicateResolver = mock(TrackDuplicateResolver::class.java),
        artistRelationRepository = relations,
    )

    @Test
    fun `a title in other upper and lower case is the same song`() {
        assertEquals(song, catalog.findByOtherName(ChartSongName(title = "white room", artistName = "Cream")))
    }

    @Test
    fun `an artist in other upper and lower case is a different artist`() {
        assertNull(catalog.findByOtherName(ChartSongName(title = "white room", artistName = "CREAM")))
    }

    @Test
    fun `a new song by a known joint name belongs to all of its artists`() {
        val duo = ArtistEntity(id = 2, name = "Drake & Future")
        val drake = ArtistEntity(id = 3, name = "Drake")
        val future = ArtistEntity(id = 4, name = "Future")
        val newSong = TrackEntity(id = 2, title = "New Song", artist = duo, artistName = duo.name)
        `when`(artists.findByName("Drake & Future")).thenReturn(duo)
        `when`(relations.findMembers(duo)).thenReturn(listOf(drake, future))
        `when`(tracks.save(any(TrackEntity::class.java))).thenReturn(newSong)

        catalog.create(ChartSongName(title = "New Song", artistName = "Drake & Future"))

        verify(relations).saveAll(
            listOf(
                ArtistRelation(collaborationArtist = duo, memberArtist = drake, track = newSong),
                ArtistRelation(collaborationArtist = duo, memberArtist = future, track = newSong),
            ),
        )
    }
}
