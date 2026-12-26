package com.ifochka.m14n.rest.accesstoken

import org.springframework.data.jpa.repository.JpaRepository

interface AccessTokenRepository : JpaRepository<AccessToken, String> {
    fun findByTokenHash(tokenHash: String): AccessToken?
}
