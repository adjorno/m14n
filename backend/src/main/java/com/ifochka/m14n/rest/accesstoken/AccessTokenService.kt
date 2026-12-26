package com.ifochka.m14n.rest.accesstoken

import com.ifochka.m14n.rest.security.ApiScope
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.HexFormat

const val ACCESS_TOKEN_PREFIX = "m14n_"
private const val RANDOM_BYTES = 32
private const val VISIBLE_LENGTH = 10

@Service
class AccessTokenService(
    private val repository: AccessTokenRepository,
    @param:Value("\${m14n.access-token.lifetime}") private val lifetime: Duration,
) {
    private val random = SecureRandom()

    fun create(firebaseUid: String): CreatedAccessToken {
        val bytes = ByteArray(RANDOM_BYTES).also(random::nextBytes)
        val token = ACCESS_TOKEN_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        val now = Instant.now()
        val saved = repository.save(
            AccessToken(
                firebaseUid = firebaseUid,
                tokenHash = hash(token),
                tokenStart = token.take(VISIBLE_LENGTH),
                scopes = ApiScope.entries.joinToString(" ") { it.value },
                createdAt = now,
                expiresAt = now + lifetime,
            ),
        )
        return CreatedAccessToken(token = token, info = saved.toInfo())
    }

    fun find(firebaseUid: String): AccessTokenInfo? = repository.findByIdOrNull(firebaseUid)?.toInfo()

    fun delete(firebaseUid: String) = repository.deleteById(firebaseUid)

    fun findValid(token: String): AccessToken? =
        repository.findByTokenHash(hash(token))?.takeIf { it.expiresAt > Instant.now() }

    private fun hash(token: String): String =
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.toByteArray()))

    private fun AccessToken.toInfo() =
        AccessTokenInfo(
            start = tokenStart,
            scopes = scopes.split(" "),
            createdAt = createdAt,
            expiresAt = expiresAt,
        )
}
