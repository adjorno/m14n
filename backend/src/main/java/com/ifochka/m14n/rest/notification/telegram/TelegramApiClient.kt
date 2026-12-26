package com.ifochka.m14n.rest.notification.telegram

import com.ifochka.m14n.data.api.KtorM14nApi
import com.ifochka.m14n.data.api.M14nApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/** The bot uses the public API like every other client, so that all channels give the same answers. */
@Configuration
class TelegramApiClient {
    @Bean
    fun m14nApi(
        @Value("\${m14n.telegram.api-url}") url: String,
        @Value("\${firebase.web-api-key}") appKey: String,
    ): M14nApi =
        KtorM14nApi(
            HttpClient(CIO) {
                expectSuccess = true
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
                defaultRequest {
                    url(url)
                    bearerAuth(appKey)
                    header("X-M14N-Client", "telegram")
                }
            },
        )
}
