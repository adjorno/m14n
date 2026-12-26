package com.ifochka.m14n.rest.search.rest

import com.ifochka.m14n.rest.catalog.domain.Artist
import com.ifochka.m14n.rest.catalog.domain.Track
import com.ifochka.m14n.rest.search.domain.CatalogSearch
import com.ifochka.m14n.rest.search.domain.CatalogSearch.Page
import com.ifochka.m14n.rest.search.domain.MergedSearchResult
import com.ifochka.m14n.rest.search.domain.SearchResult
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Search")
@RestController
class SearchController(
    private val catalogSearch: CatalogSearch,
) {
    companion object {
        private const val ALL_RESULTS = -1
        private const val NO_RESULTS = 0
        private const val MAX_RESULT_SIZE = 100

        private fun getKeywords(query: String?): List<String> {
            val theSplits = query?.split("(\\)|\\])?(\\s+|^|$)(\\(|\\[)?".toRegex())?.toTypedArray() ?: emptyArray()
            val theKeywords = mutableListOf<String>()
            for (theSplit in theSplits) {
                if (isKeyword(theSplit)) {
                    theKeywords.add(theSplit)
                }
            }
            return theKeywords
        }

        private fun isKeyword(split: String): Boolean =
            split.matches(".*\\w+.*".toRegex()) and
                !split.matches(
                    (
                        "(?i)" + "(and)" + "|(vs\\.?)" + "|(feat\\.?)" + "|(featuring)" + "|(presents)" +
                            "|(^pres\\.?\$)" +
                            "|(introducing)" + "|(starr?ing)" + "|(y)"
                    ).toRegex(),
                )
    }

    @Operation(
        summary = "Search artists and songs",
        description = "Finds artists and songs by name. Scope: `catalog:read`",
    )
    @Parameter(name = "query", description = "Words to search for.", example = "Queen")
    @Parameter(name = "artists_offset", description = "How many artists to skip.")
    @Parameter(name = "artists_size", description = "How many artists to return, at most 100. 0 for none.")
    @Parameter(name = "tracks_offset", description = "How many songs to skip.")
    @Parameter(name = "tracks_size", description = "How many songs to return, at most 100. 0 for none.")
    @Parameter(name = "alphabetical", description = "Sort by name instead of the all-time ranking.")
    @GetMapping("/v1/search")
    fun search(
        @RequestParam() query: String,
        @RequestParam(name = "artists_offset", required = false, defaultValue = "0") artistsOffset: Int,
        @RequestParam(name = "artists_size", required = false, defaultValue = "5") artistsSize: Int,
        @RequestParam(name = "tracks_offset", required = false, defaultValue = "0") tracksOffset: Int,
        @RequestParam(name = "tracks_size", required = false, defaultValue = "10") tracksSize: Int,
        @RequestParam(name = "alphabetical", required = false, defaultValue = "false") alphabetical: Boolean,
    ): MergedSearchResult {
        val theResult = MergedSearchResult()
        val theKeywords = getKeywords(query)
        if (theKeywords.isNotEmpty()) {
            var adjustedArtistsSize = artistsSize
            if (adjustedArtistsSize != NO_RESULTS) {
                val theArtistSearchResult = SearchResult<Artist>()
                if (adjustedArtistsSize > MAX_RESULT_SIZE || adjustedArtistsSize == ALL_RESULTS) {
                    adjustedArtistsSize = MAX_RESULT_SIZE
                }
                val theTotal = catalogSearch.countArtists(theKeywords)
                var theArtists = emptyList<Artist>()
                if (artistsOffset < theTotal) {
                    theArtists =
                        catalogSearch.findArtists(
                            theKeywords,
                            Page(offset = artistsOffset, size = adjustedArtistsSize, alphabetical = alphabetical),
                        )
                }
                theArtistSearchResult.results = theArtists
                theArtistSearchResult.total = theTotal
                theArtistSearchResult.offset = artistsOffset
                theResult.artists = theArtistSearchResult
            }

            var adjustedTracksSize = tracksSize
            if (adjustedTracksSize != NO_RESULTS) {
                val theTrackSearchResult = SearchResult<Track>()
                if (adjustedTracksSize > MAX_RESULT_SIZE || adjustedTracksSize == ALL_RESULTS) {
                    adjustedTracksSize = MAX_RESULT_SIZE
                }
                val theTotal = catalogSearch.countTracks(theKeywords)
                var theTracks = emptyList<Track>()
                if (artistsOffset < theTotal) {
                    theTracks =
                        catalogSearch.findTracks(
                            theKeywords,
                            Page(offset = tracksOffset, size = adjustedTracksSize, alphabetical = alphabetical),
                        )
                }
                theTrackSearchResult.results = theTracks
                theTrackSearchResult.total = theTotal
                theTrackSearchResult.offset = tracksOffset
                theResult.tracks = theTrackSearchResult
            }
        }
        return theResult
    }
}
