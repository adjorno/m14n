package com.ifochka.m14n.rest.discovery

interface SongDetailsCatalog {
    fun find(
        title: SearchText,
        artist: SearchText?,
    ): List<SongDetails>
}
