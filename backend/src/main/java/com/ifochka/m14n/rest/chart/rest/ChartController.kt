package com.ifochka.m14n.rest.chart.rest

import com.ifochka.m14n.data.model.Chart
import com.ifochka.m14n.rest.chart.domain.ChartRepository
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Charts")
@RestController
class ChartController(
    private val chartRepository: ChartRepository,
) {
    @Operation(
        summary = "List all charts",
        description = "All charts with their number, name and size. Scope: `charts:read`",
    )
    @GetMapping("/v1/charts")
    fun allCharts(): List<Chart> = chartRepository.findAll().map { it.toResponse() }
}
