package com.ifochka.m14n.rest.chart.rest

import com.ifochka.m14n.rest.chart.domain.Chart
import com.ifochka.m14n.rest.chart.domain.ChartRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class ChartController(
    private val chartRepository: ChartRepository,
) {
    @GetMapping("/v1/charts")
    fun allCharts(): Iterable<Chart> = chartRepository.findAll()
}
