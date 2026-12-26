package com.ifochka.m14n.rest.chart.domain

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository

interface ChartListRepository : CrudRepository<ChartListEntity, Long> {
    fun findByChartAndWeek(
        chart: ChartEntity,
        week: WeekEntity,
    ): ChartListEntity?

    @Query(value = "select cl from ChartListEntity cl inner join cl.week w where cl.chart = ?1 order by w.date desc")
    fun findLast(
        chart: ChartEntity,
        pageable: Pageable,
    ): Page<ChartListEntity>

    @Query(value = "select cl from ChartListEntity cl inner join cl.week w where cl.chart.id = ?1 order by w.date desc")
    fun findLast(
        chartId: Long,
        pageable: Pageable,
    ): Page<ChartListEntity>

    @Query(
        value = "select cl from ChartListEntity cl inner join cl.week w " +
            "where cl.chart = ?1 and w.date > ?2 order by w.date asc",
    )
    fun findAfter(
        chart: ChartEntity,
        date: String,
    ): List<ChartListEntity>

    @Modifying
    @Query(value = "update ChartListEntity cl set cl.previousChartListId = ?2 where cl = ?1")
    fun updatePreviousId(
        afterChartList: ChartListEntity,
        id: Long,
    )

    @Modifying
    @Query(value = "update ChartListEntity cl set cl.number = ?2 where cl = ?1")
    fun updateNumber(
        afterChartList: ChartListEntity,
        i: Int,
    )
}
