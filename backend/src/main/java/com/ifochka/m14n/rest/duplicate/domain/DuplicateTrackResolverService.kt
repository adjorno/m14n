package com.ifochka.m14n.rest.duplicate.domain

import com.ifochka.m14n.rest.catalog.domain.TrackDuplicateResolver
import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service

@Service
class DuplicateTrackResolverService(
    private val duplicateTrackRepository: DuplicateTrackRepository,
) : TrackDuplicateResolver {
    override fun findByAlternativeName(
        title: String,
        artistName: String,
    ): TrackEntity? = duplicateTrackRepository.findByIdOrNull(DuplicateTrackId(title, artistName))?.track
}
