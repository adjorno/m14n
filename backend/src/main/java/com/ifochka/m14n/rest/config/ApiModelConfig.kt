package com.ifochka.m14n.rest.config

import kotlinx.serialization.json.Json
import org.springdoc.core.customizers.OpenApiCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ApiModelConfig {
    /** Zeros have a meaning, for example a last week rank of 0 for a new song. Empty fields are left out. */
    @Bean
    fun apiJson() =
        Json {
            encodeDefaults = true
            explicitNulls = false
        }

    /** The covers come from Apple Music and are only filled in by the app. */
    @Bean
    fun withoutArtwork() =
        OpenApiCustomizer { api ->
            listOf("Artist", "Track").forEach { api.components.schemas[it]?.properties?.remove("artworkUrl") }
            api.components.schemas["Track"]?.properties?.get("firstChartDate")?.format = "date"
            api.components.schemas["DayTrack"]?.properties?.get("day")?.format = "date"
        }
}
