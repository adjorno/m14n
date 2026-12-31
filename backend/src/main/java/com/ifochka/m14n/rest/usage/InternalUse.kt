package com.ifochka.m14n.rest.usage

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

/** Recognizes our own tests, so that they do not count as real use. */
@Component
class InternalUse(
    @Value("\${m14n.internal-users}") users: Set<String>,
) {
    val users = users.map(::normalized).filter { it.isNotEmpty() }.toSet()

    fun isBy(vararg names: String?) = names.any { it != null && normalized(it) in users }

    /** Our own tests call an address that ends with "?internal". */
    fun isCurrentRequest(): Boolean {
        val attributes = RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes
        return attributes?.request?.getParameter("internal") != null
    }

    private fun normalized(name: String) = name.trim().removePrefix("@").lowercase()
}
