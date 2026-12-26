package com.ifochka.m14n.rest.catalog.rest

import com.ifochka.m14n.data.model.ArtistInfo
import com.ifochka.m14n.rest.catalog.domain.Artist
import com.ifochka.m14n.rest.catalog.domain.ArtistDuplicateResolver
import com.ifochka.m14n.rest.catalog.domain.ArtistRelationRepository
import com.ifochka.m14n.rest.catalog.domain.ArtistRepository
import com.ifochka.m14n.rest.catalog.domain.ArtistUtils
import com.ifochka.m14n.rest.rankings.domain.GlobalRankArtistRepository
import com.ifochka.m14n.rest.shared.ArtistNotFoundException
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.data.repository.findByIdOrNull
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import com.ifochka.m14n.data.model.Artist as ArtistResponse

@Tag(name = "Artists")
@RestController
open class ArtistController(
    private val artistRepository: ArtistRepository,
    private val artistDuplicateResolver: ArtistDuplicateResolver,
    private val artistRelationRepository: ArtistRelationRepository,
    private val globalRankArtistRepository: GlobalRankArtistRepository,
    private val trackController: TrackController,
) {
    @Operation(
        summary = "Get an artist",
        description = "The artist, their place in the all-time ranking, related artists and best songs. Scope: " +
            "`catalog:read`",
    )
    @Parameter(name = "id", description = "Number of the artist, for example from the search.", example = "1200")
    @Parameter(name = "relations_size", description = "How many related artists to return, 0 for all.")
    @Parameter(name = "tracks_size", description = "How many songs to return, 0 for all.")
    @GetMapping("/v1/artists/{id}")
    fun getInfo(
        @PathVariable id: Long,
        @RequestParam(name = "relations_size", required = false, defaultValue = "5") relationsSize: Int,
        @RequestParam(name = "tracks_size", required = false, defaultValue = "5") tracksSize: Int,
    ): ArtistInfo {
        val theArtist = artistRepository.findByIdOrNull(id) ?: throw ArtistNotFoundException()
        return ArtistInfo(
            artist = theArtist.toResponse(),
            globalRank = theArtist.id?.let { globalRankArtistRepository.findByArtistId(it)?.rank } ?: 0,
            artistRelations = getRelations(id, relationsSize).map { it.toResponse() },
            tracks = trackController.getTracks(theArtist, tracksSize).map { it.toResponse() },
        )
    }

    @Operation(
        summary = "Rank artists of all time",
        description = "Artists in the order of their all-time ranking. Scope: `rankings:read`",
    )
    @Parameter(name = "from", description = "First place to return, starting with 1.", example = "1")
    @Parameter(name = "size", description = "How many to return.", example = "10")
    @GetMapping("/v1/rankings/artists")
    fun getGlobalArtists(
        @RequestParam from: Long,
        @RequestParam(required = false, defaultValue = "1") size: Long,
    ): List<ArtistResponse> = artistRepository.findGlobalList(from, from + size).map { it.toResponse() }

    private fun getRelations(
        id: Long,
        size: Int,
    ): List<Artist> {
        val theArtist = artistRepository.findByIdOrNull(id) ?: throw ArtistNotFoundException()

        val directRelations = artistRelationRepository.findByArtist(theArtist)

        val collaborationArtists = directRelations
            .filter { it.memberArtist?.id == theArtist.id }
            .mapNotNull { it.collaborationArtist }

        val allRelations = if (collaborationArtists.isNotEmpty()) {
            val allCollabRelations = collaborationArtists.flatMap {
                artistRelationRepository.findByCollaborationArtist(it)
            }
            (directRelations + allCollabRelations).distinct()
        } else {
            directRelations
        }

        val collaborators = ArtistUtils.extractCollaborators(allRelations, theArtist)

        if (collaborators.isEmpty()) {
            return emptyList()
        }

        val requestedSize = if (size == 0) collaborators.size else size
        return artistRepository.sortByGlobalRank(
            ArtistUtils.asArtistIds(collaborators),
            requestedSize,
        )
    }

    @Transactional
    @RequestMapping(value = ["/artist/rename"], method = [RequestMethod.POST])
    open fun rename(
        @RequestParam id: Long,
        @RequestParam(name = "name") newName: String,
    ) {
        val theArtist = artistRepository.findByIdOrNull(id) ?: throw ArtistNotFoundException()
        val theOldName = theArtist.name ?: return
        if (!artistDuplicateResolver.prepareRename(theArtist, newName)) return
        artistRepository.rename(theArtist, newName)
        artistDuplicateResolver.recordRename(theArtist, theOldName)
        println("RENAMED! $theOldName => $newName")
    }

    open fun findArtist(artistName: String): Artist? {
        var theArtist = artistRepository.findByName(artistName)
        if (theArtist == null) {
            theArtist = artistDuplicateResolver.findByAlternativeName(artistName)
            if (theArtist != null) {
                println("FOUND DUPLICATE Artist: $artistName => ${theArtist.name}")
            }
        }
        return theArtist
    }
}
