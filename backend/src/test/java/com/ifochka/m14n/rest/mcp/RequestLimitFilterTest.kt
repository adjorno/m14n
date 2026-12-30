package com.ifochka.m14n.rest.mcp

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockFilterChain
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse

class RequestLimitFilterTest {
    private val filter = RequestLimitFilter(requestsPerMinute = 3)

    @Test
    fun `requests over the limit are refused and told when to come back`() {
        val answers = List(4) { send() }

        assertEquals(listOf(200, 200, 200, 429), answers.map { it.status })
        assertTrue(answers.last().getHeader("Retry-After")!!.toInt() in 1..21)
    }

    private fun send(): MockHttpServletResponse {
        val response = MockHttpServletResponse()
        filter.doFilter(MockHttpServletRequest("POST", "/mcp"), response, MockFilterChain())
        return response
    }
}
