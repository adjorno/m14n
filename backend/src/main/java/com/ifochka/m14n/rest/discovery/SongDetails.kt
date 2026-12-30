package com.ifochka.m14n.rest.discovery

data class SongDetails(
    val title: String,
    val artist: String,
    val charts: List<ChartResult>,
)

data class ChartResult(
    val chart: String,
    val bestPlace: Int,
    val weeksAtNumberOne: Int,
    val weeks: Int,
    val firstWeek: String,
    val lastWeek: String,
)
