package com.ifochka.m14n.rest.accesstoken

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface AccessTokenRepository : JpaRepository<AccessToken, UUID> {
    fun findByTokenHash(tokenHash: String): AccessToken?

    fun findByFirebaseUid(firebaseUid: String): List<AccessToken>

    fun deleteByFirebaseUid(firebaseUid: String)

    fun deleteByIdAndFirebaseUid(
        id: UUID,
        firebaseUid: String,
    )
}
