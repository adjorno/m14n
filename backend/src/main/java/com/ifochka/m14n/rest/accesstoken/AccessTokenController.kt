package com.ifochka.m14n.rest.accesstoken

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1/access-token")
class AccessTokenController(
    private val service: AccessTokenService,
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(authentication: Authentication): CreatedAccessToken = service.create(authentication.name)

    @GetMapping
    fun find(authentication: Authentication): ResponseEntity<AccessTokenInfo> =
        ResponseEntity.ofNullable(service.find(authentication.name))

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(authentication: Authentication) = service.delete(authentication.name)
}
