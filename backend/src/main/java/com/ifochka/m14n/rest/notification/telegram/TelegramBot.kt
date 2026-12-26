package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.data.api.M14nApi
import com.ifochka.m14n.data.model.ChartList
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.runBlocking
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.Locale

@Service
class TelegramBot(
    private val api: M14nApi,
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
        // The chart of the current week can still be missing.
        val chart = hot100(date) ?: hot100(date = null) ?: return texts.text(language, "bot.help")
        val songs = chart.chartTracks.orEmpty().sortedBy { it.rank }.take(SONGS)
        val title = texts.text(language, "bot.top-songs", texts.date(language, chart.week?.date!!))
        return "$title\n\n" + songs.joinToString("\n") { "${it.rank}. ${it.track?.artist?.name} - ${it.track?.title}" }
    }

    private fun hot100(date: LocalDate?): ChartList? =
        runBlocking { api.getChartByDate(HOT_100_ID, date?.toString()) }.getOrElse {
            if ((it as? ClientRequestException)?.response?.status == HttpStatusCode.NotFound) null else throw it
        }

    private fun languageOf(appLanguage: String?) =
        if (Locale.forLanguageTag(appLanguage.orEmpty()).language == RUSSIAN.language) RUSSIAN else Locale.ENGLISH

    private companion object {
        const val HOT_100_ID = 1L
        const val SONGS = 3
        val FIRST_CHART: LocalDate = LocalDate.parse("1958-08-04")
    }
}
