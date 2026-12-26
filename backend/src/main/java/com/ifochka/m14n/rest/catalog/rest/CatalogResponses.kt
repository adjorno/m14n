package com.ifochka.m14n.rest.catalog.rest

import com.ifochka.m14n.rest.catalog.domain.Artist
import com.ifochka.m14n.rest.catalog.domain.Track
import com.ifochka.m14n.data.model.Artist as ArtistResponse
import com.ifochka.m14n.data.model.Track as TrackResponse

fun Artist.toResponse() = ArtistResponse(id = id, name = name)

fun Track.toResponse() =
    TrackResponse(
        id = id,
        title = title,
        artist = artist?.toResponse(),
        artistName = artistName,
        firstChartDate = firstChartDate?.toString(),
        peakGlobalRank = peakGlobalRank,
        totalWeeksOnChart = totalWeeksOnChart,
    )
