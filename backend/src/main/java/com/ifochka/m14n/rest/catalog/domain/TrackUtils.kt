package com.ifochka.m14n.rest.catalog.domain

object TrackUtils {
    @JvmStatic
    fun asTrackIds(tracks: List<TrackEntity>): List<Long> = tracks.mapNotNull { it.id }

    @JvmStatic
    fun findTrack(
        tracks: List<TrackEntity>,
        trackId: Long,
    ): TrackEntity? {
        for (theTrack in tracks) {
            if (theTrack.id == trackId) {
                return theTrack
            }
        }
        return null
    }
}
