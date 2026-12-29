package com.ifochka.m14n.rest.discovery

enum class Genre(
    val charts: List<String>,
) {
    ROCK(listOf("Mainstream Rock", "Rock", "Hard Rock", "Alternative")),
    ALTERNATIVE(listOf("Alternative")),
    POP(listOf("Pop")),
    HIP_HOP(listOf("Hip-Hop", "Rap", "Rhytmic")),
    RNB(listOf("R&B", "Hip-Hop")),
    DANCE(listOf("Club", "Dance Airplay", "Electronic")),
    COUNTRY(listOf("Country")),
    LATIN(listOf("Latin")),
    CHRISTIAN(listOf("Christian", "Gospel")),
}
