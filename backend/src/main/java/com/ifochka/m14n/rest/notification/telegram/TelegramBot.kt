package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.rest.chart.domain.ChartList
import com.ifochka.m14n.rest.chart.domain.ChartListRepository
import com.ifochka.m14n.rest.chart.domain.ChartRepository
import com.ifochka.m14n.rest.chart.domain.ChartTrackRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.Locale

@Service
class TelegramBot(
    private val chartRepository: ChartRepository,
    private val chartListRepository: ChartListRepository,
    private val chartTrackRepository: ChartTrackRepository,
    private val texts: TelegramTexts,
) {
    fun answer(
        message: String,
        appLanguage: String?,
    ): String {
        val requested = RequestedDate.from(message)
        val language = requested?.language ?: languageOf(appLanguage)
        return when {
            message.startsWith("/start") -> texts.text(language, "bot.welcome")
            requested == null -> texts.text(language, "bot.help")
            requested.date > LocalDate.now() -> texts.text(language, "bot.future")
            requested.date < FIRST_CHART ->
                texts.text(language, "bot.too-early", texts.date(language, FIRST_CHART.toString())) +
                    "\n\n" + topSongs(FIRST_CHART, language)
            else -> topSongs(requested.date, language)
        }
    }

    private fun topSongs(
        date: LocalDate,
        language: Locale,
    ): String {
        val chartList = findChart(date) ?: return texts.text(language, "bot.help")
        val songs = chartTrackRepository.findByChartList(chartList).sortedBy { it.rank }.take(SONGS)
        val title = texts.text(language, "bot.top-songs", texts.date(language, chartList.week?.date!!))
        return "$title\n\n" + songs.joinToString("\n") { "${it.rank}. ${it.track}" }
    }

    private fun findChart(date: LocalDate): ChartList? =
        chartRepository.findByName("Hot 100")?.let {
            chartListRepository.findLastUntil(it, date.toString(), PageRequest.of(0, 1)).firstOrNull()
        }

    private fun languageOf(appLanguage: String?) =
        if (Locale.forLanguageTag(appLanguage.orEmpty()).language == RUSSIAN.language) RUSSIAN else Locale.ENGLISH

    private companion object {
        const val SONGS = 3
        val FIRST_CHART: LocalDate = LocalDate.parse("1958-08-04")
    }
}
