package com.ifochka.m14n.rest.security

enum class ApiScope(
    val value: String,
) {
    CATALOG("catalog:read"),
    RANKINGS("rankings:read"),
    CHARTS("charts:read"),
    ;

    val authority = "SCOPE_$value"
}
