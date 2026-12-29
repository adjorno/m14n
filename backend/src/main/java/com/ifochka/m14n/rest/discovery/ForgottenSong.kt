package com.ifochka.m14n.rest.discovery

data class ForgottenSong(
    val title: String,
    val artist: String,
    val year: Int,
    val bestPlaceInGenre: Int,
    val weeksInGenre: Int,
)
