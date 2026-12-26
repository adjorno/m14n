package com.ifochka.m14n.rest.developer

import org.springframework.beans.factory.annotation.Value
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.Instant

data class Terms(
    val version: String,
    val accepted: Boolean,
)

@Service
class TermsService(
    private val repository: DeveloperRepository,
    @param:Value("\${m14n.terms-version}") private val currentVersion: String,
) {
    fun find(firebaseUid: String): Terms =
        Terms(
            version = currentVersion,
            accepted = currentVersion.isEmpty() ||
                repository.findByIdOrNull(firebaseUid)?.termsVersion == currentVersion,
        )

    fun accept(
        version: String,
        firebaseUid: String,
    ) {
        if (version != currentVersion) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "The current version of the terms is $currentVersion")
        }
        val existing = repository.findByIdOrNull(firebaseUid)
        if (existing?.termsVersion == version) return
        val now = Instant.now()
        repository.save(
            existing?.copy(termsVersion = version, termsAcceptedAt = now)
                ?: Developer(firebaseUid = firebaseUid, termsVersion = version, termsAcceptedAt = now, createdAt = now),
        )
    }

    fun requireAccepted(firebaseUid: String) {
        if (!find(firebaseUid).accepted) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Please accept the terms and conditions first")
        }
    }
}
