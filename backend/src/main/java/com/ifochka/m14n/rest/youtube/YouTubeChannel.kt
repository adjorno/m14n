package com.ifochka.m14n.rest.youtube

import java.time.LocalDate

/** Our own channel, read with the permission of its owner. */
interface YouTubeChannel {
    fun subscribers(): Long?

    fun videosOn(day: LocalDate): List<VideoDay>
}

data class VideoDay(
    val id: String,
    val title: String,
    /** The numbers of this day, with the names YouTube gives them. */
    val numbers: Map<String, Any>,
)
