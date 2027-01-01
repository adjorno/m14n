package com.ifochka.m14n.rest.accesstoken

import com.ifochka.m14n.rest.developer.DeveloperUsage
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException
import org.springframework.security.oauth2.server.resource.introspection.OAuth2IntrospectionAuthenticatedPrincipal
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

@Component
class DatabaseTokenIntrospector(
    private val service: AccessTokenService,
    private val usage: DeveloperUsage,
) : OpaqueTokenIntrospector {
    override fun introspect(token: String): OAuth2AuthenticatedPrincipal {
        val accessToken = service.findValid(token) ?: throw BadOpaqueTokenException("Unknown or expired access token")
        usage.count(accessToken.firebaseUid, client())
        return OAuth2IntrospectionAuthenticatedPrincipal(
            accessToken.firebaseUid,
            mapOf("sub" to accessToken.firebaseUid),
            accessToken.scopes.split(" ").map { SimpleGrantedAuthority("SCOPE_$it") },
        )
    }

    private fun client() =
        (RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes)?.request?.getHeader("X-M14N-Client")
}
