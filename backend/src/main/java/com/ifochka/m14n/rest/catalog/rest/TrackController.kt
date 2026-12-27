package com.ifochka.m14n.rest.catalog.rest

import com.ifochka.m14n.data.model.Track
import com.ifochka.m14n.data.model.TrackInfo
import com.ifochka.m14n.rest.catalog.domain.ArtistEntity
import com.ifochka.m14n.rest.catalog.domain.TrackEntity
import com.ifochka.m14n.rest.catalog.domain.TrackHistoryPort
import com.ifochka.m14n.rest.catalog.domain.TrackRepository
import com.ifochka.m14n.rest.rankings.domain.GlobalRankTrackRepository
import com.ifochka.m14n.rest.shared.TrackNotFoundException
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.data.domain.Limit
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Songs")
@RestController
class TrackController(
    private val mTrackRepository: TrackRepository,
    private val mGlobalRankTrackRepository: GlobalRankTrackRepository,
    private val mTrackHistoryPort: TrackHistoryPort,
) : ITrackController {
    override fun getTracks(
        artist: ArtistEntity,
        size: Int,
    ): List<TrackEntity> =
        mTrackRepository.findWithCollaborationsByGlobalRank(
            artist,
            if (size == 0) Limit.unlimited() else Limit.of(size),
        )

    @Operation(
        summary = "Follow a song through the charts",
        description = "The rank of a song in every week, grouped by chart. Scope: `charts:read`",
    )
    @Parameter(name = "id", description = "Number of the song, for example from the search.", example = "10523")
    @Parameter(name = "chart_id", description = "Only this chart. Without it, all charts.", example = "1")
    @GetMapping("/v1/tracks/{id}/history")
    fun getTrackHistoryAPI(
        @PathVariable id: Long,
        @RequestParam(required = false, name = "chart_id") chartId: Long?,
    ): Map<String, Map<String, Int>> = getTrackHistory(id, chartId)

    override fun getTrackHistory(
        id: Long,
        chartId: Long?,
    ): Map<String, Map<String, Int>> = mTrackHistoryPort.getTrackHistory(id, chartId)

    @Operation(
        summary = "Get a song",
        description = "The song, its artist and its place in the all-time ranking. Scope: `catalog:read`",
    )
    @Parameter(name = "id", description = "Number of the song, for example from the search.", example = "10523")
    @GetMapping("/v1/tracks/{id}")
    fun getTrackInfo(
        @PathVariable id: Long,
    ): TrackInfo {
        val theTrack = mTrackRepository.findById(id).orElse(null)
            ?: throw TrackNotFoundException()
        return TrackInfo(
            track = theTrack.toResponse(),
            globalRank = theTrack.id?.let { mGlobalRankTrackRepository.findByTrackId(it)?.rank } ?: 0,
        )
    }

    @Operation(
        summary = "Rank songs of all time",
        description = "Songs in the order of their all-time ranking. Scope: `rankings:read`",
    )
    @Parameter(name = "from", description = "First place to return, starting with 1.", example = "1")
    @Parameter(name = "size", description = "How many to return.", example = "10")
    @GetMapping("/v1/rankings/tracks")
    fun getGlobalTracks(
        @RequestParam from: Long,
        @RequestParam(required = false, defaultValue = "1") size: Long,
    ): List<Track> = mTrackRepository.findGlobalList(from, from + size).map { it.toResponse() }
}
