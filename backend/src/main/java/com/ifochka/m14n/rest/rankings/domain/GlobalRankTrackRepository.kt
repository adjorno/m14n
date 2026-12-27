package com.ifochka.m14n.rest.rankings.domain

import org.springframework.data.repository.CrudRepository

interface GlobalRankTrackRepository : CrudRepository<GlobalRankTrack, Long> {
    fun findByTrackId(trackId: Long): GlobalRankTrack?
}
