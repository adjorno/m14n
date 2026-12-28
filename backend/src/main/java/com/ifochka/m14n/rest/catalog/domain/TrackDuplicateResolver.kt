package com.ifochka.m14n.rest.catalog.domain

interface TrackDuplicateResolver {
    fun findByAlternativeName(
        title: String,
        artistName: String,
    ): TrackEntity?
}
