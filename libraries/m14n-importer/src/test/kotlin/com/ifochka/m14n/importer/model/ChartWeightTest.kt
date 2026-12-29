package com.ifochka.m14n.importer.model

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class ChartWeightTest {
    @Test
    fun `a chart keeps its weight and counts twice without one`() {
        val charts = Json.decodeFromString<List<BBChartMetadata>>(
            """
            [
              {"name": "Global 200", "folder": "g", "size": 200, "start_date": "2020-09-19", "prefix": "g", "weight": 1},
              {"name": "Hot 100", "folder": "h", "size": 100, "start_date": "1958-08-04", "prefix": "h"}
            ]
            """.trimIndent(),
        )

        assertEquals(mapOf("Global 200" to 1, "Hot 100" to 2), charts.associate { it.name to it.weight })
    }
}
