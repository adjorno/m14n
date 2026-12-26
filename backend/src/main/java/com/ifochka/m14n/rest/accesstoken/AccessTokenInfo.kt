package com.ifochka.m14n.rest.accesstoken

import java.time.Instant
import java.util.UUID

data class AccessTokenInfo(
    val id: UUID,
    val start: String,
    val scopes: List<String>,
    val expiresAt: Instant,
)

data class CreatedAccessToken(
    val token: String,
    val info: AccessTokenInfo,
)
