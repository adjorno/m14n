package com.ifochka.m14n.rest.trends.domain

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import com.ifochka.m14n.rest.chart.domain.WeekEntity
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository

interface TrendTrackRepository : CrudRepository<TrendTrack, Long> {
    @Query(value = "select tt from TrendTrack tt where tt.week = ?1")
    fun findTrendsOfTheWeek(week: WeekEntity?): List<TrendTrack>?

    @Modifying
    @Query(value = "update TrendTrack tt set tt.track = ?2 where tt.track = ?1")
    fun updateTracks(
        from: TrackEntity,
        to: TrackEntity,
    )
}
