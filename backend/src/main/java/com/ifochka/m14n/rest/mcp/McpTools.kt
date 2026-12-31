package com.ifochka.m14n.rest.mcp

import com.ifochka.m14n.rest.discovery.ForgottenSong
import com.ifochka.m14n.rest.discovery.ForgottenSongPicker
import com.ifochka.m14n.rest.discovery.SearchText
import com.ifochka.m14n.rest.discovery.SongDetails
import com.ifochka.m14n.rest.discovery.SongDetailsCatalog
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component

@Component
class McpTools(
    private val forgottenSongs: ForgottenSongPicker,
    private val songDetails: SongDetailsCatalog,
    private val calls: McpCallCounter,
) {
    @McpTool(
        name = "find_forgotten_songs",
        title = "Find forgotten songs",
        description = "Songs that were known at the time, by artists who had few songs and soon disappeared. " +
            "Every call returns a different selection.",
        annotations = McpTool.McpAnnotations(
            title = "Find forgotten songs",
            readOnlyHint = true,
            destructiveHint = false,
            openWorldHint = false,
        ),
    )
    fun findForgottenSongs(
        @McpToolParam(description = "For example Rock or Dance. An unknown genre is answered with the full list")
        genre: String,
        @McpToolParam(description = "First year in which the songs came out, for example 1998") fromYear: Int,
        @McpToolParam(description = "Last year in which the songs came out, for example 2003") toYear: Int,
        @McpToolParam(description = "How many songs, 1 to 30. 10 without it", required = false) size: Int?,
    ): List<ForgottenSong> =
        calls.count(
            function = "find_forgotten_songs",
            topic = calls.topicOf(genre = genre, fromYear = fromYear, knownGenres = forgottenSongs.genres()),
        ) {
            forgottenSongs.pick(
                genre = genre,
                years = fromYear..toYear,
                size = (size ?: DEFAULT_SIZE).coerceIn(1, MAX_SIZE),
            )
        }

    @McpTool(
        name = "get_song_details",
        title = "Get song details",
        description = "How successful a song was: its best place, the weeks at number one, how long it stayed and " +
            "when, for every chart. Up to 5 songs that fit, the best match first. Without a result, try only the title.",
        annotations = McpTool.McpAnnotations(
            title = "Get song details",
            readOnlyHint = true,
            destructiveHint = false,
            openWorldHint = false,
        ),
    )
    fun getSongDetails(
        @McpToolParam(description = "Title of the song or a part of it") title: String,
        @McpToolParam(description = "Name of the artist or a part of it", required = false) artist: String?,
    ): List<SongDetails> =
        calls.count("get_song_details") {
            songDetails.find(title = SearchText(title), artist = artist?.takeIf { it.isNotBlank() }?.let(::SearchText))
        }

    private companion object {
        const val DEFAULT_SIZE = 10
        const val MAX_SIZE = 30
    }
}
