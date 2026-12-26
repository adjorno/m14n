package com.ifochka.m14n.rest.trends.domain

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import java.sql.Date

interface DayTrackRepository : CrudRepository<DayTrackEntity, Long> {
    @Modifying
    @Query(value = "update DayTrackEntity dt set dt.track = ?2 where dt.track = ?1")
    fun updateTracks(
        from: TrackEntity,
        to: TrackEntity,
    )

    @Query(value = "select dt from DayTrackEntity dt order by dt.day desc")
    fun findLast(pageable: Pageable): Page<DayTrackEntity>

    fun findByDay(day: Date): DayTrackEntity?

    fun findByDayBetween(
        from: Date,
        to: Date,
    ): List<DayTrackEntity>
}
