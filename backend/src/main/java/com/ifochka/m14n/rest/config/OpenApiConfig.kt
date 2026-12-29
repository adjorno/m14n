package com.ifochka.m14n.rest.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.servers.Server
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

private val INTRODUCTION =
    """
    Music data, already analyzed. Get the best songs of any genre and period, see what is rising right now,
    and find out which artists worked together.

    Send your access token with every request: `Authorization: Bearer YOUR_ACCESS_TOKEN`.

    | Status | Meaning |
    |---|---|
    | 400 | A value is wrong or missing |
    | 401 | The access token is missing, wrong or expired |
    | 403 | The access token does not have the scope for this request |
    | 404 | The artist, song, chart or week does not exist |

    The API is a beta version and can still change.
    """.trimIndent()

@Configuration
class OpenApiConfig(
    @param:Value("\${m14n.api-url}") private val apiUrl: String,
) {
    @Bean
    fun openApi(): OpenAPI =
        OpenAPI()
            .info(Info().title("M14N API").version("v1").description(INTRODUCTION))
            .servers(listOf(Server().url(apiUrl)))
            .components(
                Components().addSecuritySchemes(
                    "bearerAuth",
                    SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .description("Your access token. For local development also a token from POST /dev/token."),
                ),
            ).addSecurityItem(SecurityRequirement().addList("bearerAuth"))
}
