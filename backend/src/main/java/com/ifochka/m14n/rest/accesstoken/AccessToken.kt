package com.ifochka.m14n.rest.accesstoken

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "access_tokens", schema = "users")
data class AccessToken(
    @Id
    val id: UUID = UUID.randomUUID(),
    @Column(name = "firebase_uid")
    val firebaseUid: String,
    @Column(name = "token_hash")
    val tokenHash: String,
    @Column(name = "token_start")
    val tokenStart: String,
    @Column(name = "scopes")
    val scopes: String,
    @Column(name = "created_at")
    val createdAt: Instant,
    @Column(name = "expires_at")
    val expiresAt: Instant,
)
