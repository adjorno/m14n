package com.ifochka.m14n.rest.chart.domain

import com.ifochka.m14n.data.model.BestArtist
import java.time.LocalDate

interface BestArtistCatalog {
    fun find(
        chartId: Long,
        from: LocalDate?,
        to: LocalDate?,
        size: Int,
    ): List<BestArtist>
}
