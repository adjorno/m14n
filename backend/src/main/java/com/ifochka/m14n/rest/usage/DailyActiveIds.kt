package com.ifochka.m14n.rest.usage

import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

/** Tells how many IDs were new and how many came back. The IDs stay in our database. */
@Component
class DailyActiveIds(
    private val jdbcClient: JdbcClient,
    private val usage: ProductUsage,
    private val internalUse: InternalUse,
) {
    private val sql = ClassPathResource("sql/active-ids.sql").getContentAsString(Charsets.UTF_8)

    // Before midnight, so that the numbers belong to this day. A later login would replace the one of today.
    @Scheduled(cron = "\${m14n.daily-totals.cron}", zone = "UTC")
    fun record() =
        jdbcClient
            .sql(sql)
            .param("internal", internalUse.users.joinToString(","))
            .query { row, _ ->
                UsageEvent(
                    name = "day finished",
                    channel = if (row.getString("people") == DEVELOPERS) "developers" else "app",
                    details = mapOf(
                        "people" to row.getString("people"),
                        "new" to row.getInt("new"),
                        "returned" to row.getInt("returned"),
                        "active" to row.getInt("active"),
                    ),
                )
            }.list()
            .forEach(usage::record)

    private companion object {
        const val DEVELOPERS = "developers"
    }
}
