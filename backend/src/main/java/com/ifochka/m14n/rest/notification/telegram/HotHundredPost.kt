package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.rest.catalog.domain.TrackHistoryPort
import com.ifochka.m14n.rest.chart.domain.ChartListRepository
import com.ifochka.m14n.rest.chart.domain.ChartRepository
import com.ifochka.m14n.rest.chart.domain.ChartTrack
import com.ifochka.m14n.rest.chart.domain.ChartTrackRepository
import com.ifochka.m14n.rest.chart.domain.WeekRepository
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Service
class HotHundredPost(
    private val chartRepository: ChartRepository,
    private val weekRepository: WeekRepository,
    private val chartListRepository: ChartListRepository,
    private val chartTrackRepository: ChartTrackRepository,
    private val trackHistory: TrackHistoryPort,
    private val channel: PublicChannel,
) {
    fun publish(date: String) {
        val chart = chartRepository.findByName(CHART_NAME)
        val week = weekRepository.findByDate(date)
        val chartList = if (chart != null && week != null) chartListRepository.findByChartAndWeek(chart, week) else null
        val entries = chartList?.let { chartTrackRepository.findByChartList(it) }.orEmpty().sortedBy { it.rank }
        val numberOne = entries.firstOrNull { it.rank == 1 } ?: return
        val highestDebut = entries.firstOrNull { it.lastWeekRank == 0 && isDebut(it, date) }
        val biggestJump = entries.filter { it.lastWeekRank > it.rank }.maxByOrNull { it.lastWeekRank - it.rank }

        val sections = listOfNotNull(
            "🏆 The new Hot 100, ${LocalDate.parse(date).format(DATE_FORMAT)}",
            "Number 1 (${describeLastWeek(numberOne)})\n${numberOne.track}",
            highestDebut?.let { "Highest new song: number ${it.rank}\n${it.track}" },
            biggestJump?.let { "Biggest jump: from ${it.lastWeekRank} to ${it.rank}\n${it.track}" },
        )
        channel.post(sections.joinToString("\n\n"))
    }

    private fun describeLastWeek(entry: ChartTrack) =
        when (entry.lastWeekRank) {
            0 -> "not in the chart last week"
            entry.rank -> "same as last week"
            else -> "last week ${entry.lastWeekRank}"
        }

    // A song without a position last week can also be an old song that returns, for example at Christmas.
    private fun isDebut(
        entry: ChartTrack,
        date: String,
    ): Boolean {
        val history = trackHistory.getTrackHistory(entry.track?.id!!, entry.chartList?.chart?.id!!)
        return history.values.flatMap { it.keys }.minOrNull() == date
    }

    private companion object {
        const val CHART_NAME = "Hot 100"
        val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)
    }
}
