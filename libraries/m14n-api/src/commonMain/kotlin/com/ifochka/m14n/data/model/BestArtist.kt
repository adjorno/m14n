package com.ifochka.m14n.data.model

import kotlinx.serialization.Serializable

@Serializable
data class BestArtist(
    val artist: Artist,
    val points: Long,
    val songs: Int,
)
