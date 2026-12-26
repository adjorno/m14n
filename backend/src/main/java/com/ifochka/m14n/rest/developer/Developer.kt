package com.ifochka.m14n.rest.developer

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "developers", schema = "users")
data class Developer(
    @Id
    @Column(name = "firebase_uid")
    val firebaseUid: String,
    @Column(name = "terms_version")
    val termsVersion: String,
    @Column(name = "terms_accepted_at")
    val termsAcceptedAt: Instant,
    @Column(name = "created_at", updatable = false)
    val createdAt: Instant,
)
