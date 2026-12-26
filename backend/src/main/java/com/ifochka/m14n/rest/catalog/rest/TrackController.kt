package com.ifochka.m14n.rest.catalog.rest

import com.ifochka.m14n.rest.catalog.domain.Artist
import com.ifochka.m14n.rest.catalog.domain.Track
import com.ifochka.m14n.rest.catalog.domain.TrackHistoryPort
import com.ifochka.m14n.rest.catalog.domain.TrackRepository
import com.ifochka.m14n.rest.catalog.domain.TrackUtils
import com.ifochka.m14n.rest.catalog.rest.dtos.TrackInfo
import com.ifochka.m14n.rest.rankings.domain.GlobalRankTrackRepository
import com.ifochka.m14n.rest.shared.M14n
import com.ifochka.m14n.rest.shared.TrackNotFoundException
import jakarta.persistence.EntityManager
import org.springframework.data.domain.Limit
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
class TrackController(
    private val mTrackRepository: TrackRepository,
    private val mEntityManager: EntityManager,
    private val mGlobalRankTrackRepository: GlobalRankTrackRepository,
    private val mTrackHistoryPort: TrackHistoryPort,
) : ITrackController {
    override fun getTracks(
        artist: Artist,
        size: Int,
    ): List<Track> =
        mTrackRepository.findWithCollaborationsByGlobalRank(
            artist,
            if (size == 0) Limit.unlimited() else Limit.of(size),
        )

    @GetMapping("/v1/charts/{id}/best-tracks")
    fun bestTracks(
        @PathVariable("id") chartId: Long,
        @RequestParam(value = "from", required = false) @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING)
        from: LocalDate?,
        @RequestParam(value = "to", required = false) @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING)
        to: LocalDate?,
        @RequestParam(value = "size", required = false, defaultValue = "100") size: Int,
    ): Iterable<Track> {
        @Suppress("UNCHECKED_CAST")
        val results = mEntityManager
            .createNativeQuery(TrackUtils.getBestTracksQuery(hasFrom = from != null, hasTo = to != null))
            .setParameter("chartId", chartId)
            .setParameter("size", size)
            .apply {
                from?.let { setParameter("from", it) }
                to?.let { setParameter("to", it) }
            }.resultList as List<Array<Any>>

        return results.map { row ->
            val artist = Artist(
                id = (row[7] as? Number)?.toLong(),
                name = row[8] as String,
                nameNormalized = row[9] as? String,
            )
            Track(
                id = (row[0] as? Number)?.toLong(),
                title = row[1] as String,
                artist = artist,
                artistName = row[3] as? String,
                firstChartDate = (row[4] as? java.sql.Date)?.toLocalDate(),
                peakGlobalRank = (row[5] as? Number)?.toInt(),
                totalWeeksOnChart = (row[6] as? Number)?.toInt() ?: 0,
            )
        }
    }

    @GetMapping("/v1/tracks/{id}/history")
    fun getTrackHistoryAPI(
        @PathVariable id: Long,
        @RequestParam(required = false, name = "chart_id") chartId: Long?,
    ): Map<String, Map<String, Int>> = getTrackHistory(id, chartId)

    override fun getTrackHistory(
        id: Long,
        chartId: Long?,
    ): Map<String, Map<String, Int>> = mTrackHistoryPort.getTrackHistory(id, chartId)

    @GetMapping("/v1/tracks/{id}")
    fun getTrackInfo(
        @PathVariable id: Long,
    ): TrackInfo {
        val theTrack = mTrackRepository.findById(id).orElse(null)
            ?: throw TrackNotFoundException()
        val theTrackInfo = TrackInfo()
        theTrackInfo.track = theTrack
        theTrackInfo.globalRank = theTrack.id?.let { mGlobalRankTrackRepository.findByTrackId(it)?.rank } ?: 0
        return theTrackInfo
    }

    @GetMapping("/v1/rankings/tracks")
    fun getGlobalTracks(
        @RequestParam from: Long,
        @RequestParam(required = false, defaultValue = "1") size: Long,
    ): List<Track> {
        val theGlobalTracks = mTrackRepository.findGlobalList(from, from + size)
        return theGlobalTracks
    }
}
