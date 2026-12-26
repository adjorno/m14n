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
    private val counter: BotRequestCounter,
) {
    fun answer(
        message: String,
        appLanguage: String?,
    ): String {
        val requested = RequestedDate.from(message)
        val language = requested?.language ?: languageOf(appLanguage)
        val request = kindOf(message, requested?.date)
        counter.count(request, language)
        return when (request) {
            BotRequest.START -> texts.text(language, "bot.welcome")
            BotRequest.DATE_IN_FUTURE -> texts.text(language, "bot.future")
            BotRequest.DATE_BEFORE_CHARTS ->
                texts.text(language, "bot.too-early", texts.date(language, FIRST_CHART.toString())) +
                    "\n\n" + topSongs(FIRST_CHART, language)
            BotRequest.DATE -> topSongs(requested?.date!!, language)
            BotRequest.NOT_UNDERSTOOD -> texts.text(language, "bot.help")
        }
    }

    private fun kindOf(
        message: String,
        date: LocalDate?,
    ) = when {
        message.startsWith("/start") -> BotRequest.START
        date == null -> BotRequest.NOT_UNDERSTOOD
        date > LocalDate.now() -> BotRequest.DATE_IN_FUTURE
        date < FIRST_CHART -> BotRequest.DATE_BEFORE_CHARTS
        else -> BotRequest.DATE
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
