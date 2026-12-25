package com.ifochka.m14n.rest

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.fail

class TemporaryFailingTest {
    @Test
    fun `fails on purpose`() {
        fail("Temporary test of the CI check")
    }
}
