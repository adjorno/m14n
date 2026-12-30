package com.ifochka.m14n.rest.mcp

import com.ifochka.m14n.rest.discovery.ForgottenSong
import com.ifochka.m14n.rest.discovery.ForgottenSongPicker
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component

@Component
class McpTools(
    private val forgottenSongs: ForgottenSongPicker,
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
        forgottenSongs.pick(
            genre = genre,
            years = fromYear..toYear,
            size = (size ?: DEFAULT_SIZE).coerceIn(1, MAX_SIZE),
        )

    private companion object {
        const val DEFAULT_SIZE = 10
        const val MAX_SIZE = 30
    }
}
