package com.ifochka.m14n.rest.usage

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

class InternalUseTest {
    private val internalUse = InternalUse(setOf(" @Our_Name", "me@example.com"))

    @AfterEach
    fun reset() = RequestContextHolder.resetRequestAttributes()

    @Test
    fun `our own accounts are recognized, however they are written`() {
        assertTrue(internalUse.isBy("our_name"))
        assertTrue(internalUse.isBy(null, "Me@Example.com"))
        assertFalse(internalUse.isBy("someone", null))
    }

    @Test
    fun `nobody is internal without a list`() {
        assertFalse(InternalUse(setOf("")).isBy("", null))
    }

    @Test
    fun `only an address with internal is a test`() {
        assertFalse(internalUse.isCurrentRequest())
        request("genre" to "Rock")
        assertFalse(internalUse.isCurrentRequest())
        request("internal" to "")
        assertTrue(internalUse.isCurrentRequest())
    }

    private fun request(parameter: Pair<String, String>) {
        val request = MockHttpServletRequest().apply { setParameter(parameter.first, parameter.second) }
        RequestContextHolder.setRequestAttributes(ServletRequestAttributes(request))
    }
}
