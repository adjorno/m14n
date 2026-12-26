package com.ifochka.m14n.rest.chart.rest

import com.ifochka.m14n.rest.chart.domain.ChartList
import com.ifochka.m14n.rest.chart.domain.ChartListRepository
import com.ifochka.m14n.rest.chart.domain.ChartRepository
import com.ifochka.m14n.rest.chart.domain.ChartTrackRepository
import com.ifochka.m14n.rest.chart.domain.WeekRepository
import com.ifochka.m14n.rest.shared.ChartListNotFoundException
import com.ifochka.m14n.rest.shared.ChartNotFoundException
import com.ifochka.m14n.rest.shared.M14n
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.data.domain.PageRequest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@Tag(name = "Charts")
@RestController
class ChartListController(
    private val chartListRepository: ChartListRepository,
    private val chartTrackRepository: ChartTrackRepository,
    private val weekRepository: WeekRepository,
    private val chartRepository: ChartRepository,
) {
    @Operation(
        summary = "Get one week of a chart",
        description = "All songs of a chart in one week with their rank and the rank of the week before. Scope: " +
            "`charts:read`",
    )
    @Parameter(name = "id", description = "Number of the chart, 1 is the Hot 100.", example = "1")
    @Parameter(name = "date", description = "First chart since this date, or the latest.", example = "1985-07-13")
    @GetMapping("/v1/charts/{id}")
    fun getChartListByDate(
        @PathVariable("id") chartId: Long,
        @RequestParam(required = false) @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING) date: LocalDate?,
    ): ChartList {
        val theChart = chartRepository.findByIdOrNull(chartId) ?: throw ChartNotFoundException()
        var theChartList: ChartList? = null
        if (date == null) {
            theChartList = chartListRepository.findLast(theChart, PageRequest.of(0, 1)).content.firstOrNull()
        } else {
            val theWeeks = weekRepository.findClosest(date.toString())
            if (!theWeeks.isNullOrEmpty()) {
                theChartList = chartListRepository.findByChartAndWeek(theChart, theWeeks[0])
            }
        }
        if (theChartList == null) {
            throw ChartListNotFoundException()
        }
        return getPrintableChartList(theChartList)
    }

    private fun getPrintableChartList(chartList: ChartList): ChartList {
        val theChartTracks = chartTrackRepository.findByChartList(chartList)
        chartList.chartTracks = theChartTracks
        return chartList
    }
}
