package com.ifochka.m14n.importer.model

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ChartWeightTest {
    @Test
    fun `a chart keeps its weight`() {
        assertEquals(1, readChart(""", "weight": 1""").weight)
    }

    @Test
    fun `the import stops when a chart has no weight`() {
        assertFailsWith<SerializationException> { readChart("") }
    }

    private fun readChart(weight: String): BBChartMetadata =
        Json.decodeFromString(
            """{"name": "Global 200", "folder": "g", "size": 200, "start_date": "2020-09-19", "prefix": "g"$weight}""",
        )
}
