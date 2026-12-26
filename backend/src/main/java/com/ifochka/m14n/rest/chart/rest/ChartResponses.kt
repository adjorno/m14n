package com.ifochka.m14n.rest.chart.rest

import com.ifochka.m14n.data.model.Week
import com.ifochka.m14n.rest.catalog.rest.toResponse
import com.ifochka.m14n.rest.chart.domain.Chart
import com.ifochka.m14n.rest.chart.domain.ChartList
import com.ifochka.m14n.rest.chart.domain.ChartTrack
import com.ifochka.m14n.data.model.Chart as ChartResponse
import com.ifochka.m14n.data.model.ChartList as ChartListResponse
import com.ifochka.m14n.data.model.ChartTrack as ChartTrackResponse

fun Chart.toResponse() =
    ChartResponse(
        id = id,
        name = name,
        listSize = listSize,
        startDate = startDate,
        endDate = endDate,
    )

fun ChartList.toResponse(tracks: List<ChartTrack>) =
    ChartListResponse(
        id = id,
        chart = chart?.toResponse(),
        week = week?.let { Week(id = it.id, date = it.date) },
        chartTracks = tracks.map {
            ChartTrackResponse(track = it.track?.toResponse(), rank = it.rank, lastWeekRank = it.lastWeekRank)
        },
    )
