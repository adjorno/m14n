package com.ifochka.m14n.rest.catalog.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table

@Entity
@Table(name = "ARTIST_RELATION")
data class ArtistRelation(
    @Id
    @Column(name = "_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @OneToOne
    @JoinColumn(name = "collaboration_artist_id")
    var collaborationArtist: ArtistEntity? = null,
    @OneToOne
    @JoinColumn(name = "member_artist_id")
    var memberArtist: ArtistEntity? = null,
    @OneToOne
    @JoinColumn(name = "track_id")
    var track: TrackEntity? = null,
) {
    constructor(collaborationArtist: ArtistEntity?, memberArtist: ArtistEntity?, track: TrackEntity?) :
        this(null, collaborationArtist, memberArtist, track)
}
