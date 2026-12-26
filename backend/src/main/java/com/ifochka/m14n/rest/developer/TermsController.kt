package com.ifochka.m14n.rest.developer

import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/terms")
class TermsController(
    private val service: TermsService,
) {
    @GetMapping
    fun find(authentication: Authentication): Terms = service.find(authentication.name)

    @PutMapping("/{version}/acceptance")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun accept(
        @PathVariable version: String,
        authentication: Authentication,
    ) = service.accept(version, authentication.name)
}
