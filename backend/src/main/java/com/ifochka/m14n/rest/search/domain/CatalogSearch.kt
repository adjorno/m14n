package com.ifochka.m14n.rest.search.domain

import com.ifochka.m14n.rest.catalog.domain.ArtistEntity
import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import jakarta.persistence.EntityManager
import jakarta.persistence.Query
import org.springframework.stereotype.Repository

@Repository
class CatalogSearch(
    private val entityManager: EntityManager,
) {
    fun countArtists(keywords: List<String>): Int =
        count("SELECT COUNT(*) FROM artist WHERE ${artistFilter(keywords)}", keywords)

    fun countTracks(keywords: List<String>): Int =
        count("SELECT COUNT(*) FROM track WHERE ${trackFilter(keywords)}", keywords)

    @Suppress("UNCHECKED_CAST")
    fun findArtists(
        keywords: List<String>,
        page: Page,
    ): List<ArtistEntity> {
        val sql = if (page.alphabetical) {
            "SELECT artist.* FROM artist WHERE ${artistFilter(keywords)} ORDER BY artist.name"
        } else {
            "SELECT artist.* FROM artist JOIN global_rank_artist ranking ON ranking.artist_id = artist._id " +
                "WHERE ${artistFilter(keywords)} ORDER BY ranking.rank"
        }
        val query = entityManager.createNativeQuery(sql, ArtistEntity::class.java).bind(keywords).limit(page)
        return query.resultList as List<ArtistEntity>
    }

    @Suppress("UNCHECKED_CAST")
    fun findTracks(
        keywords: List<String>,
        page: Page,
    ): List<TrackEntity> {
        val sql = if (page.alphabetical) {
            "SELECT track.* FROM track JOIN artist ON artist._id = track.artist_id " +
                "WHERE ${trackFilter(keywords)} ORDER BY artist.name, track.title"
        } else {
            "SELECT track.* FROM track JOIN global_rank_track ranking ON ranking.track_id = track._id " +
                "WHERE ${trackFilter(keywords)} ORDER BY ranking.rank"
        }
        val query = entityManager.createNativeQuery(sql, TrackEntity::class.java).bind(keywords).limit(page)
        return query.resultList as List<TrackEntity>
    }

    private fun count(
        sql: String,
        keywords: List<String>,
    ): Int = (entityManager.createNativeQuery(sql).bind(keywords).singleResult as Number).toInt()

    private fun artistFilter(keywords: List<String>) =
        keywords.indices.joinToString(" AND ") { "artist.name ILIKE :keyword$it" }

    // UNION ALL instead of OR, because PostgreSQL can use the trigram indexes only this way.
    private fun trackFilter(keywords: List<String>) =
        keywords.indices.joinToString(" AND ") {
            "track._id IN (SELECT _id FROM track WHERE title ILIKE :keyword$it " +
                "UNION ALL SELECT t._id FROM track t JOIN artist a ON a._id = t.artist_id WHERE a.name ILIKE :keyword$it)"
        }

    private fun Query.bind(keywords: List<String>): Query =
        keywords.foldIndexed(this) { index, query, keyword ->
            query.setParameter("keyword$index", "%${keyword.replace(LIKE_WILDCARDS, "\\\\$0")}%")
        }

    private fun Query.limit(page: Page): Query = setFirstResult(page.offset).setMaxResults(page.size)

    data class Page(
        val offset: Int,
        val size: Int,
        val alphabetical: Boolean,
    )

    private companion object {
        val LIKE_WILDCARDS = Regex("[\\\\%_]")
    }
}
