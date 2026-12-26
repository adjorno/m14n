package com.ifochka.m14n.data.api

import com.ifochka.m14n.data.model.ArtistInfo
import com.ifochka.m14n.data.model.Chart
import com.ifochka.m14n.data.model.ChartList
import com.ifochka.m14n.data.model.DayTrack
import com.ifochka.m14n.data.model.MergedSearchResult
import com.ifochka.m14n.data.model.Track
import com.ifochka.m14n.data.model.TrackInfo
import com.ifochka.m14n.data.model.Trends
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post

private const val ARTIST_RELATIONS_SIZE = 10
private const val ARTIST_TRACKS_SIZE = 5

class KtorM14nApi(
    private val httpClient: HttpClient,
) : M14nApi {
    override suspend fun getAllCharts(): Result<List<Chart>> =
        runCatching {
            httpClient.get("/v1/charts").body()
        }

    override suspend fun getChartByDate(
        chartId: Long,
        date: String?,
    ): Result<ChartList> =
        runCatching {
            httpClient.get("/v1/charts/$chartId") {
                date?.let { parameter("date", it) }
            }.body()
        }

    override suspend fun getTrends(date: String?): Result<Trends> =
        runCatching {
            httpClient.get("/v1/trends") {
                date?.let { parameter("date", it) }
            }.body()
        }

    override suspend fun getDayTrack(date: String?): Result<DayTrack> =
        runCatching {
            httpClient.get("/v1/track-of-the-day") {
                date?.let { parameter("date", it) }
            }.body()
        }

    override suspend fun getBestTracks(
        chartId: Long,
        from: String?,
        to: String?,
        size: Int,
    ): Result<List<Track>> =
        runCatching {
            httpClient.get("/v1/charts/$chartId/best-tracks") {
                from?.let { parameter("from", it) }
                to?.let { parameter("to", it) }
                parameter("size", size)
            }.body()
        }

    override suspend fun search(
        query: String,
        artistsSize: Int,
        tracksSize: Int,
    ): Result<MergedSearchResult> =
        runCatching {
            httpClient.get("/v1/search") {
                parameter("query", query)
                parameter("artists_size", artistsSize)
                parameter("tracks_size", tracksSize)
            }.body()
        }

    override suspend fun getTrackInfo(trackId: Long): Result<TrackInfo> =
        runCatching {
            httpClient.get("/v1/tracks/$trackId").body()
        }

    override suspend fun getTrackHistory(trackId: Long): Result<Map<String, Map<String, Int>>> =
        runCatching {
            httpClient.get("/v1/tracks/$trackId/history").body()
        }

    override suspend fun getArtistInfo(artistId: Long): Result<ArtistInfo> =
        runCatching {
            httpClient.get("/v1/artists/$artistId") {
                parameter("relations_size", ARTIST_RELATIONS_SIZE)
                parameter("tracks_size", ARTIST_TRACKS_SIZE)
            }.body()
        }

    override suspend fun syncUser(): Result<Unit> =
        runCatching {
            httpClient.post("/v1/user/sync")
            Unit
        }
}
