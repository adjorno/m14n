package com.ifochka.m14n.rest.rankings.domain

import org.springframework.data.repository.CrudRepository

interface GlobalRankArtistRepository : CrudRepository<GlobalRankArtist, Long> {
    fun findByArtistId(artistId: Long): GlobalRankArtist?
}
