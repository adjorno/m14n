package com.ifochka.m14n.rest.notification

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import org.springframework.stereotype.Service

data class ChartSongName(
    val title: String,
    val artistName: String,
)

interface SongCatalog {
    fun findByName(name: ChartSongName): TrackEntity?

    fun findByOtherName(name: ChartSongName): TrackEntity?

    fun create(name: ChartSongName): TrackEntity
}

@Service
class ChartSongMatcher(
    private val catalog: SongCatalog,
) {
    /** Finds or creates the songs of one chart in one week, in the same order. */
    fun match(names: List<ChartSongName>): List<TrackEntity> {
        val exactMatches = names.distinct().associateWith { catalog.findByName(it) }
        val matchedIds = exactMatches.values.mapNotNull { it?.id }.toMutableSet()
        val songs = exactMatches.mapValues { (name, exactMatch) ->
            // Two names on the same chart in the same week are two different songs.
            exactMatch
                ?: catalog.findByOtherName(name)?.takeIf { matchedIds.add(it.id!!) }
                ?: catalog.create(name)
        }
        return names.map(songs::getValue)
    }
}
