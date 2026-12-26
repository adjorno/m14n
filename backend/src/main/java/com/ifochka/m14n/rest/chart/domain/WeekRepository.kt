package com.ifochka.m14n.rest.chart.domain

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository

interface WeekRepository : CrudRepository<WeekEntity, Long> {
    @Query(value = "select w from WeekEntity w order by w.date desc")
    fun findLastWeek(pageable: Pageable): Page<WeekEntity>?

    fun findByDate(chartDate: String): WeekEntity?

    @Query(value = "select w from WeekEntity w where w.date >= ?1 order by w.date asc")
    fun findClosest(chartDate: String): List<WeekEntity>?
}
