package com.ifochka.m14n.rest.chart.domain

import org.springframework.data.repository.CrudRepository

interface ChartRepository : CrudRepository<ChartEntity, Long> {
    fun findByName(chartName: String): ChartEntity?
}
