package com.ifochka.m14n.rest.trends.rest

import com.ifochka.m14n.data.model.DayTrack
import com.ifochka.m14n.data.model.TrendList
import com.ifochka.m14n.data.model.Trends
import com.ifochka.m14n.rest.catalog.rest.toResponse
import com.ifochka.m14n.rest.chart.domain.ChartListRepository
import com.ifochka.m14n.rest.chart.domain.WeekRepository
import com.ifochka.m14n.rest.shared.M14n
import com.ifochka.m14n.rest.shared.TrackNotFoundException
import com.ifochka.m14n.rest.shared.WeekNotFoundException
import com.ifochka.m14n.rest.trends.domain.DayTrackRepository
import com.ifochka.m14n.rest.trends.domain.DayTrackService
import com.ifochka.m14n.rest.trends.domain.TrendTrackRepository
import com.ifochka.m14n.rest.trends.domain.TrendsService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.data.domain.PageRequest
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@Tag(name = "Trends")
@RestController
class TrendsController(
    private val mWeekRepository: WeekRepository,
    private val mChartListRepository: ChartListRepository,
    private val mTrendTrackRepository: TrendTrackRepository,
    private val mTrendsService: TrendsService,
    private val mDayTrackRepository: DayTrackRepository,
    private val mDayTrackService: DayTrackService,
) : ITrendsController {
    companion object {
        private const val LIST_SIZE_PER_TYPE = 10
    }

    @Operation(
        summary = "See the trends of a week",
        description = "Songs that gained the most, new songs, songs that climb fastest, and all-time favorites " +
            "that are in the charts. Scope: `charts:read`",
    )
    @Parameter(name = "date", description = "Date of a chart week. Without it, the latest one.", example = "2026-12-26")
    @GetMapping("/v1/trends")
    fun getTrendsAPI(
        @RequestParam(required = false) @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING) date: LocalDate?,
    ): Trends {
        val theWeek = (
            if (date == null) {
                mChartListRepository.findLast(1L, PageRequest.of(0, 1)).content.firstOrNull()?.week
            } else {
                mWeekRepository.findByDate(date.toString())
            }
        ) ?: throw WeekNotFoundException()
        val theTrendTracks = mTrendTrackRepository.findTrendsOfTheWeek(theWeek) ?: emptyList()
        val trendLists = theTrendTracks
            .filter { it.type?.id != null && it.track != null }
            .groupBy { it.type?.id }
            .values
            .map {
                val type = it.first().type
                TrendList(
                    name = type?.description ?: type?.name,
                    tracks = it.take(LIST_SIZE_PER_TYPE).mapNotNull { trend -> trend.track?.toResponse() },
                )
            }
        return Trends(week = theWeek.date, trendLists = trendLists)
    }

    @Operation(
        summary = "Get the song of the day",
        description = "One selected song for a day. Scope: `charts:read`",
    )
    @Parameter(name = "date", description = "The day. Without it, the latest one.")
    @GetMapping("/v1/track-of-the-day")
    fun dayTrack(
        @RequestParam(required = false) @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING) date: LocalDate?,
    ): DayTrack {
        val theOne = if (date != null) {
            mDayTrackRepository.findByDay(java.sql.Date.valueOf(date))
        } else {
            mDayTrackRepository.findLast(PageRequest.of(0, 1)).content.firstOrNull()
        }
        if (theOne == null) throw TrackNotFoundException()
        return DayTrack(id = theOne.id, track = theOne.track?.toResponse(), day = theOne.day?.toString())
    }

    @Transactional
    @RequestMapping(value = ["/track/day"], method = [RequestMethod.POST])
    fun updateDayTrack(
        @RequestParam @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING) date: String,
    ) {
        mDayTrackService.updateDayTrack(date)
    }

    @RequestMapping(value = ["/generateTrends"], method = [RequestMethod.POST])
    fun generateTrendsAPI(
        @RequestParam() @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING) week: String,
        @RequestParam(required = false, defaultValue = "0") type: Int,
    ) {
        generateTrends(week, type.toLong())
    }

    override fun generateTrends(
        week: String,
        type: Long,
    ) {
        mTrendsService.generateTrends(week, type)
    }
}
