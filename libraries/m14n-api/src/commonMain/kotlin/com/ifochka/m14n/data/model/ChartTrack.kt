package com.ifochka.m14n.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ChartTrack(
    val track: Track? = null,
    val rank: Int = 0,
    val lastWeekRank: Int = 0,
)

val ChartTrack.rankChange: Int
    get() = if (lastWeekRank == 0) 0 else lastWeekRank - rank

val ChartTrack.isDebut: Boolean
    get() = lastWeekRank == 0

val ChartTrack.isUp: Boolean
    get() = rankChange > 0

val ChartTrack.isDown: Boolean
    get() = rankChange < 0
