package com.ifochka.m14n.rest.mcp

import com.ifochka.m14n.rest.discovery.CachedForgottenSongCatalog
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

@Component
@ConditionalOnProperty("spring.ai.mcp.server.enabled")
class ForgottenSongPreloader(
    private val catalog: CachedForgottenSongCatalog,
) {
    // Runs at the start, and often enough that one failed run does not empty the cache.
    @Scheduled(fixedDelay = 2, timeUnit = TimeUnit.HOURS)
    fun preload() = catalog.refresh()
}
