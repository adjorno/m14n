package com.ifochka.m14n.rest.catalog.domain

interface ArtistDuplicateResolver {
    fun findByAlternativeName(name: String): ArtistEntity?

    /** Returns false if the rename is blocked by a different artist. */
    fun prepareRename(
        artist: ArtistEntity,
        newName: String,
    ): Boolean

    fun recordRename(
        artist: ArtistEntity,
        oldName: String,
    )
}
