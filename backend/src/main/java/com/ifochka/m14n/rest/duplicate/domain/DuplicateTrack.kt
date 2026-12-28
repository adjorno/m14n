package com.ifochka.m14n.rest.duplicate.domain

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import java.io.Serializable

data class DuplicateTrackId(
    var duplicateTitle: String? = null,
    var duplicateArtistName: String? = null,
) : Serializable {
    companion object {
        private const val serialVersionUID = 1L
    }
}

@Entity
@Table(name = "DUPLICATE_TRACK")
@IdClass(DuplicateTrackId::class)
data class DuplicateTrack(
    @Id
    @Column(name = "DUPLICATE_TITLE")
    var duplicateTitle: String? = null,
    @Id
    @Column(name = "DUPLICATE_ARTIST_NAME")
    var duplicateArtistName: String? = null,
    @OneToOne
    @JoinColumn(name = "TRACK_ID")
    var track: TrackEntity? = null,
)
