package com.ifochka.m14n.rest.youtube

import java.time.LocalDate

/** Our own channel, read with the permission of its owner. */
interface YouTubeChannel {
    fun subscribers(): Long?

    fun videosOn(day: LocalDate): List<VideoDay>

    /** Where people found our videos, such as the feed of Shorts or the search. */
    fun sourcesOn(day: LocalDate): List<ViewsFrom>

    fun countriesOn(day: LocalDate): List<ViewsFrom>
}

data class VideoDay(
    val id: String,
    val title: String,
    /** The numbers of this day, with the names YouTube gives them. */
    val numbers: Map<String, Any>,
)

data class ViewsFrom(
    val origin: String,
    val numbers: Map<String, Any>,
)
