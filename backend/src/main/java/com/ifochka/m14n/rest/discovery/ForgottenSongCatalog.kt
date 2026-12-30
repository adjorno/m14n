package com.ifochka.m14n.rest.discovery

interface ForgottenSongCatalog {
    fun genres(): List<String>

    fun songsOf(genre: String): List<ForgottenSong>
}
