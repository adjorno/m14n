package com.ifochka.m14n.rest.chart.rest

import com.ifochka.m14n.data.model.BestArtist
import com.ifochka.m14n.rest.chart.domain.BestArtistCatalog
import com.ifochka.m14n.rest.chart.domain.ChartRepository
import com.ifochka.m14n.rest.shared.ChartNotFoundException
import com.ifochka.m14n.rest.shared.M14n
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

private const val MAX_SIZE = 100

@Tag(name = "Artists")
@RestController
class BestArtistsController(
    private val chartRepository: ChartRepository,
    private val bestArtistCatalog: BestArtistCatalog,
) {
    @Operation(
        summary = "Find the best artists of a period",
        description = "The most successful artists of one chart, for example of the 90s. " +
            "A song of several artists counts for each of them, and they share its points. " +
            "Scope: `charts:read`",
    )
    @Parameter(name = "id", description = "Number of the chart, 1 is the Hot 100.", example = "1")
    @Parameter(name = "from", description = "First day of the period.", example = "1990-01-01")
    @Parameter(name = "to", description = "Last day of the period.", example = "1999-12-31")
    @Parameter(name = "size", description = "How many to return, at most 100.", example = "10")
    @GetMapping("/v1/charts/{id}/best-artists")
    fun bestArtists(
        @PathVariable("id") chartId: Long,
        @RequestParam(value = "from", required = false) @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING)
        from: LocalDate?,
        @RequestParam(value = "to", required = false) @DateTimeFormat(pattern = M14n.CHART_DATE_FORMAT_STRING)
        to: LocalDate?,
        @RequestParam(value = "size", required = false, defaultValue = "100") size: Int,
    ): List<BestArtist> {
        if (!chartRepository.existsById(chartId)) throw ChartNotFoundException()
        return bestArtistCatalog.find(
            chartId = chartId,
            from = from,
            to = to,
            size = size.coerceIn(1, MAX_SIZE),
        )
    }
}
