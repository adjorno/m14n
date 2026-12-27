package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SongHtmlTest {
    private val song = TrackEntity(title = "Cecilia <Live>", artistName = "Simon & Garfunkel")

    @Test
    fun specialCharactersDoNotBreakThePost() {
        assertEquals("<b>Simon &amp; Garfunkel – Cecilia &lt;Live&gt;</b>", song.toHtml())
    }

    @Test
    fun theLinkContainsTheWholeSong() {
        assertEquals(
            "https://www.youtube.com/results?search_query=Simon+%26+Garfunkel+-+Cecilia+%3CLive%3E",
            song.youTubeSearch(),
        )
    }
}
