package com.ifochka.m14n.rest.accesstoken

import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException
import org.springframework.security.oauth2.server.resource.introspection.OAuth2IntrospectionAuthenticatedPrincipal
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector
import org.springframework.stereotype.Component

@Component
class DatabaseTokenIntrospector(
    private val service: AccessTokenService,
) : OpaqueTokenIntrospector {
    override fun introspect(token: String): OAuth2AuthenticatedPrincipal {
        val accessToken = service.findValid(token) ?: throw BadOpaqueTokenException("Unknown or expired access token")
        return OAuth2IntrospectionAuthenticatedPrincipal(
            accessToken.firebaseUid,
            mapOf("sub" to accessToken.firebaseUid),
            accessToken.scopes.split(" ").map { SimpleGrantedAuthority("SCOPE_$it") },
        )
    }
}
