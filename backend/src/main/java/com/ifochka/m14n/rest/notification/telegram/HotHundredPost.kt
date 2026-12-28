package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.rest.catalog.domain.TrackHistoryPort
import com.ifochka.m14n.rest.chart.domain.ChartListRepository
import com.ifochka.m14n.rest.chart.domain.ChartRepository
import com.ifochka.m14n.rest.chart.domain.ChartTrackEntity
import com.ifochka.m14n.rest.chart.domain.ChartTrackRepository
import com.ifochka.m14n.rest.chart.domain.WeekRepository
import org.springframework.stereotype.Service
import java.util.Locale

@Service
class HotHundredPost(
    private val chartRepository: ChartRepository,
    private val weekRepository: WeekRepository,
    private val chartListRepository: ChartListRepository,
    private val chartTrackRepository: ChartTrackRepository,
    private val trackHistory: TrackHistoryPort,
    private val texts: TelegramTexts,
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

        channel.post { locale ->
            listOfNotNull(
                texts.text(locale, "hot-100", texts.date(locale, date)),
                texts.text(locale, "number-one", describeLastWeek(locale, numberOne)) +
                    "\n${numberOne.track?.toHtml()}",
                highestDebut?.let { texts.text(locale, "highest-debut", it.rank) + "\n${it.track?.toHtml()}" },
                biggestJump?.let {
                    texts.text(locale, "biggest-jump", it.lastWeekRank, it.rank) + "\n${it.track?.toHtml()}"
                },
            ).joinToString("\n\n")
        }
    }

    private fun describeLastWeek(
        locale: Locale,
        entry: ChartTrackEntity,
    ) = when (entry.lastWeekRank) {
        0 -> texts.text(locale, "last-week.none")
        entry.rank -> texts.text(locale, "last-week.same")
        else -> texts.text(locale, "last-week.position", entry.lastWeekRank)
    }

    // A song without a position last week can also be an old song that returns, for example at Christmas.
    private fun isDebut(
        entry: ChartTrackEntity,
        date: String,
    ): Boolean {
        val history = trackHistory.getTrackHistory(entry.track?.id!!, entry.chartList?.chart?.id!!)
        return history.values.flatMap { it.keys }.minOrNull() == date
    }

    private companion object {
        const val CHART_NAME = "Hot 100"
    }
}
