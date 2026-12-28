package com.ifochka.m14n.rest.notification

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ChartSongMatcherTest {
    private val kept = ChartSongName(title = "(How To Be A) Millionaire", artistName = "ABC")
    private val duplicate = ChartSongName(title = "How To Be A Millionaire", artistName = "ABC")
    private val catalog = InMemorySongCatalog(songs = listOf(kept), otherNames = mapOf(duplicate to kept))
    private val matcher = ChartSongMatcher(catalog)

    @Test
    fun `a known duplicate name belongs to the song that is kept`() {
        assertEquals(listOf(kept.title), matcher.match(listOf(duplicate)).map { it.title })
        assertEquals(1, catalog.size)
    }

    @Test
    fun `both names on the same chart in the same week are two songs`() {
        assertEquals(
            listOf(duplicate.title, kept.title),
            matcher.match(listOf(duplicate, kept)).map { it.title },
        )
    }

    @Test
    fun `an unknown song is created`() {
        val unknown = ChartSongName(title = "The Look Of Love", artistName = "ABC")

        assertEquals(listOf(kept.title, unknown.title), matcher.match(listOf(kept, unknown)).map { it.title })
        assertEquals(2, catalog.size)
    }
}

private class InMemorySongCatalog(
    songs: List<ChartSongName>,
    private val otherNames: Map<ChartSongName, ChartSongName>,
) : SongCatalog {
    private val tracks = mutableMapOf<ChartSongName, TrackEntity>().also { tracks ->
        songs.forEachIndexed { index, name -> tracks[name] = name.toTrack(index + 1L) }
    }

    val size get() = tracks.size

    override fun findByName(name: ChartSongName) = tracks[name]

    override fun findByOtherName(name: ChartSongName) = otherNames[name]?.let { tracks[it] }

    override fun create(name: ChartSongName) = tracks.getOrPut(name) { name.toTrack(tracks.size + 1L) }

    private fun ChartSongName.toTrack(id: Long) = TrackEntity(id = id, title = title, artistName = artistName)
}
