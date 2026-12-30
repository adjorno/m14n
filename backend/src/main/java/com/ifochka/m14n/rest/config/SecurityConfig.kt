package com.ifochka.m14n.rest.config

import com.ifochka.m14n.rest.accesstoken.ACCESS_TOKEN_PREFIX
import com.ifochka.m14n.rest.security.ApiKeyAuthFilter
import com.ifochka.m14n.rest.security.ApiScope
import com.ifochka.m14n.rest.security.FirebaseJwtGrantedAuthoritiesConverter
import jakarta.servlet.DispatcherType
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.AuthenticationManagerResolver
import org.springframework.security.authentication.ProviderManager
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider
import org.springframework.security.oauth2.server.resource.authentication.OpaqueTokenAuthenticationProvider
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableWebSecurity
class SecurityConfig(
    @param:Value("\${firebase.web-api-key}") private val apiKey: String,
    private val jwtDecoder: JwtDecoder,
    private val tokenIntrospector: OpaqueTokenIntrospector,
) {
    // Public paths: no OAuth2 filter — BearerTokenAuthenticationFilter never runs here.
    @Bean
    @Order(1)
    fun publicFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .securityMatcher(
                "/swagger-ui/**",
                "/swagger-ui.html",
                "/v3/api-docs/**",
                "/dev/token",
                "/auth/google/custom-token",
                "/auth/apple/custom-token",
                "/auth/apple/callback",
                "/integrity/verify",
                "/telegram/webhook",
                "/mcp",
            )
            .cors { it.configurationSource(corsSource()) }
            .csrf { it.disable() }
            .authorizeHttpRequests { it.anyRequest().permitAll() }
        return http.build()
    }

    // All other paths: require a Firebase token of an app user or an access token of a developer.
    @Bean
    @Order(2)
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .cors { it.configurationSource(corsSource()) }
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests { auth ->
                auth
                    .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                    .requestMatchers(HttpMethod.POST, "/admin/claims").hasRole("ADMIN")
                    // User sync is available to any authenticated user (anonymous or registered).
                    .requestMatchers(HttpMethod.POST, "/v1/user/sync").hasRole("USER")
                    .requestMatchers("/v1/access-tokens/**", "/v1/terms/**").hasRole("REGISTERED")
                    // All other POST endpoints in this API are intentionally admin-only (data mutation).
                    .requestMatchers(HttpMethod.POST, "/**").hasRole("ADMIN")
                    .requestMatchers("/duplicate/artist", "/duplicate/track").hasRole("ADMIN")
                    .requestMatchers("/v1/search", "/v1/artists/*", "/v1/tracks/*").hasAuthority(
                        ApiScope.CATALOG.authority,
                    )
                    .requestMatchers("/v1/rankings/**").hasAuthority(ApiScope.RANKINGS.authority)
                    .requestMatchers("/v1/charts/**", "/v1/tracks/*/history", "/v1/trends", "/v1/track-of-the-day")
                    .hasAuthority(ApiScope.CHARTS.authority)
                    .anyRequest().hasRole("USER")
            }
            .addFilterBefore(ApiKeyAuthFilter(apiKey), BearerTokenAuthenticationFilter::class.java)
            .oauth2ResourceServer { it.authenticationManagerResolver(authenticationManagerResolver()) }
        return http.build()
    }

    private fun authenticationManagerResolver(): AuthenticationManagerResolver<HttpServletRequest> {
        val converter = JwtAuthenticationConverter().apply {
            setJwtGrantedAuthoritiesConverter(FirebaseJwtGrantedAuthoritiesConverter())
        }
        val appUserProvider = JwtAuthenticationProvider(jwtDecoder).apply { setJwtAuthenticationConverter(converter) }
        val appUsers = ProviderManager(appUserProvider)
        val developers = ProviderManager(OpaqueTokenAuthenticationProvider(tokenIntrospector))
        return AuthenticationManagerResolver { request ->
            val token = DefaultBearerTokenResolver().resolve(request).orEmpty()
            if (token.startsWith(ACCESS_TOKEN_PREFIX)) developers else appUsers
        }
    }

    private fun corsSource() =
        UrlBasedCorsConfigurationSource().apply {
            registerCorsConfiguration(
                "/**",
                CorsConfiguration().apply {
                    addAllowedOriginPattern("*")
                    addAllowedHeader("*")
                    addAllowedMethod("*")
                },
            )
        }
}
