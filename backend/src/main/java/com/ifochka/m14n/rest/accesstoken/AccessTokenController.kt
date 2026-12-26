package com.ifochka.m14n.rest.accesstoken

import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/v1/access-tokens")
class AccessTokenController(
    private val service: AccessTokenService,
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(authentication: Authentication): CreatedAccessToken = service.create(authentication.name)

    @GetMapping
    fun findAll(authentication: Authentication): List<AccessTokenInfo> = service.findAll(authentication.name)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable id: UUID,
        authentication: Authentication,
    ) = service.delete(id, authentication.name)
}
