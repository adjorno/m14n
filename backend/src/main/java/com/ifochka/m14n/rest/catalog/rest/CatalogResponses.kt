package com.ifochka.m14n.rest.catalog.rest

import com.ifochka.m14n.data.model.Artist
import com.ifochka.m14n.data.model.Track
import com.ifochka.m14n.rest.catalog.domain.ArtistEntity
import com.ifochka.m14n.rest.catalog.domain.TrackEntity

fun ArtistEntity.toResponse() = Artist(id = id, name = name)

fun TrackEntity.toResponse() =
    Track(
        id = id,
        title = title,
        artist = artist?.toResponse(),
        artistName = artistName,
        firstChartDate = firstChartDate?.toString(),
        peakGlobalRank = peakGlobalRank,
        totalWeeksOnChart = totalWeeksOnChart,
    )
