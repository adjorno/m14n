package com.ifochka.m14n.rest.notification

import com.ifochka.m14n.rest.catalog.domain.ArtistDuplicateResolver
import com.ifochka.m14n.rest.catalog.domain.ArtistEntity
import com.ifochka.m14n.rest.catalog.domain.ArtistRepository
import com.ifochka.m14n.rest.catalog.domain.TrackDuplicateResolver
import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import com.ifochka.m14n.rest.catalog.domain.TrackRepository
import org.springframework.stereotype.Service

@Service
class DatabaseSongCatalog(
    private val artistRepository: ArtistRepository,
    private val trackRepository: TrackRepository,
    private val artistDuplicateResolver: ArtistDuplicateResolver,
    private val trackDuplicateResolver: TrackDuplicateResolver,
) : SongCatalog {
    override fun findByName(name: ChartSongName): TrackEntity? =
        artistRepository.findByName(name.artistName)?.let { trackRepository.findByTitleAndArtist(name.title, it) }

    override fun findByOtherName(name: ChartSongName): TrackEntity? =
        trackDuplicateResolver.findByAlternativeName(name.title, name.artistName)
            ?: artistDuplicateResolver.findByAlternativeName(name.artistName)
                ?.let { trackRepository.findByTitleAndArtist(name.title, it) }

    override fun create(name: ChartSongName): TrackEntity {
        val artist = artistRepository.findByName(name.artistName)
            ?: artistDuplicateResolver.findByAlternativeName(name.artistName)
                ?.takeIf { trackRepository.findByTitleAndArtist(name.title, it) == null }
            ?: artistRepository.save(ArtistEntity(name = name.artistName))
        return trackRepository.save(TrackEntity(title = name.title, artist = artist, artistName = artist.name))
    }
}
