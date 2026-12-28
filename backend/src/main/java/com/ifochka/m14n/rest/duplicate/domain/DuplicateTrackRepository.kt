package com.ifochka.m14n.rest.duplicate.domain

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository

interface DuplicateTrackRepository : CrudRepository<DuplicateTrack, DuplicateTrackId> {
    @Modifying
    @Query(value = "update DuplicateTrack dt set dt.track = ?2 where dt.track = ?1")
    fun updateTracks(
        from: TrackEntity,
        to: TrackEntity,
    )
}
