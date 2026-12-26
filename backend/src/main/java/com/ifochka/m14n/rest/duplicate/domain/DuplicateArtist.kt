package com.ifochka.m14n.rest.duplicate.domain

import com.ifochka.m14n.rest.catalog.domain.ArtistEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table

@Entity
@Table(name = "DUPLICATE_ARTIST")
data class DuplicateArtist(
    @Id
    @Column(name = "DUPLICATE_NAME")
    var duplicateName: String? = null,
    @OneToOne
    @JoinColumn(name = "ARTIST_ID")
    var artist: ArtistEntity? = null,
)
