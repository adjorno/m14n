package com.ifochka.m14n.rest.notification

import com.ifochka.m14n.rest.catalog.domain.ArtistDuplicateResolver
import com.ifochka.m14n.rest.catalog.domain.ArtistEntity
import com.ifochka.m14n.rest.catalog.domain.ArtistRelation
import com.ifochka.m14n.rest.catalog.domain.ArtistRelationRepository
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
    private val artistRelationRepository: ArtistRelationRepository,
) : SongCatalog {
    override fun findByName(name: ChartSongName): TrackEntity? =
        artistRepository.findByName(name.artistName)?.let { trackRepository.findByTitleAndArtist(name.title, it) }

    override fun findByOtherName(name: ChartSongName): TrackEntity? =
        trackDuplicateResolver.findByAlternativeName(name.title, name.artistName)
            ?: findIgnoringCase(name.title, artistRepository.findByName(name.artistName))
            ?: findIgnoringCase(name.title, artistDuplicateResolver.findByAlternativeName(name.artistName))

    override fun create(name: ChartSongName): TrackEntity {
        val artist = artistRepository.findByName(name.artistName)
            ?: artistDuplicateResolver.findByAlternativeName(name.artistName)
                ?.takeIf { trackRepository.findByTitleAndArtist(name.title, it) == null }
            ?: artistRepository.save(ArtistEntity(name = name.artistName))
        val track = trackRepository.save(TrackEntity(title = name.title, artist = artist, artistName = artist.name))
        linkToMembers(track, artist)
        return track
    }

    private fun linkToMembers(
        track: TrackEntity,
        jointArtist: ArtistEntity,
    ) {
        val links = artistRelationRepository.findMembers(jointArtist).map { member ->
            ArtistRelation(collaborationArtist = jointArtist, memberArtist = member, track = track)
        }
        artistRelationRepository.saveAll(links)
    }

    // Only for titles: artists such as Cream and CREAM are different.
    private fun findIgnoringCase(
        title: String,
        artist: ArtistEntity?,
    ): TrackEntity? =
        artist?.let {
            trackRepository.findByTitleAndArtist(title, it)
                ?: trackRepository.findFirstByTitleIgnoreCaseAndArtistOrderById(title, it)
        }
}
