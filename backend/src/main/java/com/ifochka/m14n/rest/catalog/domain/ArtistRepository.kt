package com.ifochka.m14n.rest.catalog.domain

import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository

interface ArtistRepository : CrudRepository<ArtistEntity, Long> {
    fun findByName(artistName: String): ArtistEntity?

    @Modifying
    @Query(value = "update ArtistEntity a set a.name = ?2 where a = ?1")
    fun rename(
        artist: ArtistEntity,
        newName: String,
    )

    @Query(
        value = "SELECT ARTIST._ID, ARTIST.NAME, ARTIST.NAME_NORMALIZED FROM ARTIST\n" +
            "LEFT JOIN GLOBAL_RANK_ARTIST ON GLOBAL_RANK_ARTIST.ARTIST_ID = ARTIST._ID\n" +
            "WHERE ARTIST._ID IN (?1)\n" +
            "ORDER BY GLOBAL_RANK_ARTIST.RANK NULLS LAST, ARTIST.NAME\n" + "LIMIT ?2",
        nativeQuery = true,
    )
    fun sortByGlobalRank(
        ids: List<Long>,
        size: Int,
    ): List<ArtistEntity>

    @Query(
        value = "SELECT ARTIST._ID, ARTIST.NAME, ARTIST.NAME_NORMALIZED FROM GLOBAL_RANK_ARTIST\n" +
            "INNER JOIN ARTIST ON ARTIST._ID = GLOBAL_RANK_ARTIST.ARTIST_ID\n" +
            "WHERE GLOBAL_RANK_ARTIST.RANK >= ?1 AND GLOBAL_RANK_ARTIST.RANK < ?2\n" +
            "ORDER BY GLOBAL_RANK_ARTIST.RANK",
        nativeQuery = true,
    )
    fun findGlobalList(
        from: Long,
        to: Long,
    ): List<ArtistEntity>

    fun findByNameLike(name: String): List<ArtistEntity>
}
