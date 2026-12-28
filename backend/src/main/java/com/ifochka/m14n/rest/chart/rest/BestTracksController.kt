package com.ifochka.m14n.rest.chart.rest

import com.ifochka.m14n.data.model.Artist
import com.ifochka.m14n.data.model.Track
import com.ifochka.m14n.rest.chart.domain.BestTracksQuery
import com.ifochka.m14n.rest.chart.domain.ChartRepository
import com.ifochka.m14n.rest.shared.ChartNotFoundException
import com.ifochka.m14n.rest.shared.M14n
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.persistence.EntityManager
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@Tag(name = "Songs")
@RestController
class BestTracksController(
    private val chartRepository: ChartRepository,
    private val entityManager: EntityManager,
) {
    @Operation(
        summary = "Find the best songs of a period",
        description = "The most successful songs of one chart, for example of a summer or a school year. " +
            "Scope: `charts:read`",
    )
    @Parameter(name = "id", description = "Number of the chart, 1 is the Hot 100.", example = "1")
    @Parameter(name = "from", description = "First day of the period.", example = "1994-06-01")
    @Parameter(name = "to", description = "Last day of the period.", example = "1994-09-01")
    @Parameter(name = "size", description = "How many to return.", example = "10")
    @GetMapping("/v1/charts/{id}/best-tracks")
    fun bestTracks(
        @PathVariable("id") chartId: Long,
        @RequestParam(value = "from", required = false) @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING)
        from: LocalDate?,
        @RequestParam(value = "to", required = false) @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING)
        to: LocalDate?,
        @RequestParam(value = "size", required = false, defaultValue = "100") size: Int,
    ): List<Track> {
        if (!chartRepository.existsById(chartId)) throw ChartNotFoundException()
        @Suppress("UNCHECKED_CAST")
        val results = entityManager
            .createNativeQuery(BestTracksQuery.text(hasFrom = from != null, hasTo = to != null))
            .setParameter("chartId", chartId)
            .setParameter("size", size)
            .apply {
                // The dates are stored as text. A real date would exclude the first day.
                from?.let { setParameter("from", it.toString()) }
                to?.let { setParameter("to", it.toString()) }
            }.resultList as List<Array<Any?>>

        return results.map { row ->
            val artist = Artist(
                id = (row[7] as? Number)?.toLong(),
                name = row[8] as String,
            )
            Track(
                id = (row[0] as? Number)?.toLong(),
                title = row[1] as String,
                artist = artist,
                artistName = row[3] as? String,
                firstChartDate = row[4]?.toString(),
                peakGlobalRank = (row[5] as? Number)?.toInt(),
                totalWeeksOnChart = (row[6] as? Number)?.toInt() ?: 0,
            )
        }
    }
}
