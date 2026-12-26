package com.ifochka.m14n.rest.notification.telegram

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.time.LocalDate
import java.util.Locale

class RequestedDateTest {
    @ParameterizedTest
    @ValueSource(strings = ["15.07.1990", "15.7.1990", "1990-07-15", "15/07/1990", " 15.07.1990 "])
    fun understandsNumbers(text: String) {
        assertEquals(RequestedDate(date = BIRTHDAY, language = null), RequestedDate.from(text))
    }

    @ParameterizedTest
    @ValueSource(strings = ["15 July 1990", "15 july 1990", "July 15, 1990", "15th July 1990", "Jul 15 1990"])
    fun understandsEnglish(text: String) {
        assertEquals(RequestedDate(date = BIRTHDAY, language = Locale.ENGLISH), RequestedDate.from(text))
    }

    @ParameterizedTest
    @ValueSource(strings = ["15 июля 1990", "15 Июля 1990 года", "15 июля 1990г."])
    fun understandsRussian(text: String) {
        assertEquals(RequestedDate(date = BIRTHDAY, language = RUSSIAN), RequestedDate.from(text))
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "hello", "1990", "31.02.1990", "Wham"])
    fun ignoresEverythingElse(text: String) {
        assertNull(RequestedDate.from(text))
    }

    private companion object {
        val BIRTHDAY: LocalDate = LocalDate.of(1990, 7, 15)
    }
}
