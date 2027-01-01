package com.ifochka.m14n.rest.developer

import com.ifochka.m14n.rest.usage.InternalUse
import com.ifochka.m14n.rest.usage.ProductUsage
import com.ifochka.m14n.rest.usage.UsageEvent
import jakarta.annotation.PreDestroy
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** Counts the requests with an access token, and remembers the day when a developer last used the API. */
@Component
class DeveloperUsage(
    private val jdbcClient: JdbcClient,
    private val usage: ProductUsage,
    private val internalUse: InternalUse,
) {
    private val days = ConcurrentHashMap<String, DayOfDeveloper>()
    private val requests = ConcurrentHashMap<Requests, AtomicInteger>()

    fun count(
        firebaseUid: String,
        client: String?,
    ) {
        val today = LocalDate.now(ZoneOffset.UTC)
        val day = days[firebaseUid]?.takeIf { it.date == today } ?: startDay(firebaseUid, today)
        val from = if (client == DEVELOPER_SITE) "developer site" else "own program"
        requests.computeIfAbsent(Requests(from, day.internal)) { AtomicInteger() }.incrementAndGet()
    }

    private fun startDay(
        firebaseUid: String,
        today: LocalDate,
    ): DayOfDeveloper {
        jdbcClient
            .sql("UPDATE users.developers SET last_used_on = :today WHERE firebase_uid = :uid")
            .param("today", today)
            .param("uid", firebaseUid)
            .update()
        val email = jdbcClient
            .sql("SELECT coalesce(email, '') FROM users.profiles WHERE firebase_uid = :uid")
            .param("uid", firebaseUid)
            .query(String::class.java)
            .optional()
            .orElse(null)
        return DayOfDeveloper(today, internalUse.isBy(firebaseUid, email)).also { days[firebaseUid] = it }
    }

    // Also before a restart, so that no request is lost.
    @PreDestroy
    @Scheduled(cron = "\${m14n.daily-totals.cron}", zone = "UTC")
    fun record() =
        requests.forEach { (kind, counter) ->
            val count = counter.getAndSet(0)
            if (count == 0) return@forEach
            usage.record(
                UsageEvent(
                    name = "API used",
                    channel = "developers",
                    details = mapOf("from" to kind.from, "requests" to count),
                    internal = kind.internal,
                ),
            )
        }

    private data class DayOfDeveloper(
        val date: LocalDate,
        val internal: Boolean,
    )

    private data class Requests(
        val from: String,
        val internal: Boolean,
    )

    private companion object {
        const val DEVELOPER_SITE = "docs"
    }
}
