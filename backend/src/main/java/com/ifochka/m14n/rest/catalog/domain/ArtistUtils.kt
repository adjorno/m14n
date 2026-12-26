package com.ifochka.m14n.rest.catalog.domain

import java.util.regex.Pattern

object ArtistUtils {
    val PATTERN_DUET_WITH: Pattern = Pattern.compile("\\([D|d]uet [W|w]ith (.+)\\)")
    val PATTERN_WITH: Pattern = Pattern.compile("\\([W|w]ith (.+)\\)")
    val PATTERN_FEATURING: Pattern = Pattern.compile("\\([F|f]eaturing (.+)\\)")

    @JvmStatic
    fun equalsEasy(
        a1: String,
        a2: String,
    ): Boolean = a1.equals(a2, ignoreCase = true)

    @JvmStatic
    fun equals(
        a1: String,
        a2: String,
    ): Boolean {
        val aa1 = artistAlternatives(a1)
        val aa2 = artistAlternatives(a2)
        for (i in aa1.indices) {
            for (j in aa2.indices) {
                if (aa1[i].equals(aa2[j], ignoreCase = true)) {
                    return true
                }
            }
        }
        return false
    }

    @JvmStatic
    fun artistAlternatives(artistName: String): Array<String> = arrayOf(artistName)

    @JvmStatic
    fun optimizeName(original: String): String =
        optimizeFeaturing(
            optimizeWith(
                optimizeDuetWith(
                    original.replace("(?i) featuring ".toRegex(), " feat. ")
                        .replace("(?i) with ".toRegex(), " & ")
                        .replace("(?i) / ".toRegex(), " & "),
                ),
            ),
        )

    @JvmStatic
    fun optimizeDuetWith(artistName: String): String {
        val m = PATTERN_DUET_WITH.matcher(artistName)
        if (m.find()) {
            val duet = m.group(1) ?: return artistName
            val toReplace = m.group()
            return artistName.replace("\\($toReplace\\)".toRegex(), "& $duet")
        }
        return artistName
    }

    @JvmStatic
    fun optimizeWith(artistName: String): String {
        val m = PATTERN_WITH.matcher(artistName)
        if (m.find()) {
            val duet = m.group(1)
            val toReplace = m.group()
            return artistName.replace("\\($toReplace\\)".toRegex(), "& $duet")
        }
        return artistName
    }

    @JvmStatic
    fun optimizeFeaturing(artistName: String): String {
        val m = PATTERN_FEATURING.matcher(artistName)
        if (m.find()) {
            val duet = m.group(1)
            val toReplace = m.group()
            return artistName.replace("\\($toReplace\\)".toRegex(), "feat. $duet")
        }
        return artistName
    }

    @JvmStatic
    fun splitCollaboration(artist: String): Array<String> =
        artist.lowercase()
            .split(
                "( & )|" +
                    "(, )|" +
                    "( and )|" +
                    "( vs\\.? )|" +
                    "( feat\\.? )|" +
                    "( y )|" +
                    "( / )|" +
                    "( presents )|" +
                    "( pres\\.? )|" +
                    "( starr?ing )|" +
                    "( introducing )|" +
                    "| ( \\+ )".toRegex(),
            ).toTypedArray()

    @JvmStatic
    fun asCollaborationArtists(artistRelations: List<ArtistRelation>): List<ArtistEntity> =
        artistRelations.mapNotNull { it.collaborationArtist }

    @JvmStatic
    fun asMemberArtists(artistRelations: List<ArtistRelation>): List<ArtistEntity> =
        artistRelations.mapNotNull { it.memberArtist }

    @JvmStatic
    fun extractCollaborators(
        artistRelations: List<ArtistRelation>,
        excludeArtist: ArtistEntity,
    ): List<ArtistEntity> {
        val collaborators = mutableSetOf<ArtistEntity>()

        artistRelations.filter { it.collaborationArtist?.id == excludeArtist.id }
            .forEach { it.memberArtist?.let { member -> collaborators.add(member) } }

        val collaborationsAsMember = artistRelations
            .filter { it.memberArtist?.id == excludeArtist.id }
            .mapNotNull { it.collaborationArtist }
            .toSet()

        collaborationsAsMember.forEach { collab ->
            artistRelations.filter {
                it.collaborationArtist?.id == collab.id && it.memberArtist?.id != excludeArtist.id
            }
                .forEach { it.memberArtist?.let { member -> collaborators.add(member) } }
        }

        return collaborators.toList()
    }

    @JvmStatic
    fun asArtistIds(artists: List<ArtistEntity>): List<Long> = artists.mapNotNull { it.id }

    @JvmStatic
    fun asArtists(tracks: List<TrackEntity>): List<ArtistEntity> = tracks.mapNotNull { it.artist }
}
