package com.ifochka.m14n.rest.accesstoken

import java.time.Instant

data class AccessTokenInfo(
    val start: String,
    val scopes: List<String>,
    val createdAt: Instant,
    val expiresAt: Instant,
)

data class CreatedAccessToken(
    val token: String,
    val info: AccessTokenInfo,
)
