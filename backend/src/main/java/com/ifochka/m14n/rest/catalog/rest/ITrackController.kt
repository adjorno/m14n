package com.ifochka.m14n.rest.catalog.rest

import com.ifochka.m14n.rest.catalog.domain.ArtistEntity
import com.ifochka.m14n.rest.catalog.domain.TrackEntity

interface ITrackController {
    fun getTracks(
        artist: ArtistEntity,
        size: Int,
    ): List<TrackEntity>

    fun getTrackHistory(
        id: Long,
        chartId: Long?,
    ): Map<String, Map<String, Int>>
}
