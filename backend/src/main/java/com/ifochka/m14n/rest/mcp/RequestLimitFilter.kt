package com.ifochka.m14n.rest.mcp

import io.github.bucket4j.Bucket
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.filter.OncePerRequestFilter
import java.time.Duration

// One limit for everyone: users of the same AI assistant share its addresses, so they cannot be told apart.
class RequestLimitFilter(
    requestsPerMinute: Long,
) : OncePerRequestFilter() {
    private val bucket = Bucket
        .builder()
        .addLimit { it.capacity(requestsPerMinute).refillGreedy(requestsPerMinute, Duration.ofMinutes(1)) }
        .build()

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val probe = bucket.tryConsumeAndReturnRemaining(1)
        if (probe.isConsumed) {
            filterChain.doFilter(request, response)
        } else {
            val seconds = Duration.ofNanos(probe.nanosToWaitForRefill).toSeconds() + 1
            response.setHeader(HttpHeaders.RETRY_AFTER, seconds.toString())
            response.status = HttpStatus.TOO_MANY_REQUESTS.value()
        }
    }
}
