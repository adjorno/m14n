package com.ifochka.m14n.rest.discovery

interface ForgottenSongCatalog {
    fun songsOf(genre: Genre): List<ForgottenSong>
}
