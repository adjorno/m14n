package com.ifochka.m14n.rest.discovery

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class SearchTextTest {
    @Test
    fun `punctuation does not matter`() {
        assertEquals("%Don%t%Speak%", SearchText("Don’t Speak!").pattern)
        assertEquals("%Beyoncé%", SearchText(" Beyoncé ").pattern)
    }

    @Test
    fun `a search without letters and digits is refused`() {
        listOf("", "%", "_ %").forEach { assertThrows<IllegalArgumentException> { SearchText(it) } }
    }
}
