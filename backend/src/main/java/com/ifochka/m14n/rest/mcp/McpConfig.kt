package com.ifochka.m14n.rest.mcp

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.Ordered

@Configuration
class McpConfig {
    @Bean
    fun mcpRequestLimit(
        @Value("\${m14n.mcp.requests-per-minute}") requestsPerMinute: Long,
    ) = FilterRegistrationBean(RequestLimitFilter(requestsPerMinute)).apply {
        addUrlPatterns("/mcp")
        // After the filter that counts requests, so that refused requests are counted too.
        order = Ordered.HIGHEST_PRECEDENCE + 2
    }
}
