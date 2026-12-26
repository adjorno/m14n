package com.ifochka.m14n.rest.duplicate.domain

import com.ifochka.m14n.rest.catalog.domain.ArtistEntity
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository

interface DuplicateArtistRepository : CrudRepository<DuplicateArtist, String> {
    @Modifying
    @Query(value = "update DuplicateArtist da set da.artist = ?2 where da.artist = ?1")
    fun updateArtists(
        from: ArtistEntity,
        to: ArtistEntity,
    )

    fun findByDuplicateName(name: String): DuplicateArtist?

    fun findByArtist(artist: ArtistEntity): List<DuplicateArtist>

    @Modifying
    @Query(value = "update DuplicateArtist da set da.duplicateName = ?2 where da = ?1")
    fun rename(
        duplicateArtist: DuplicateArtist,
        optimizedName: String,
    )
}
