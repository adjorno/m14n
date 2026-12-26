package com.ifochka.m14n.rest.shared

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.ErrorResponseException

abstract class NotFoundException(
    detail: String,
) : ErrorResponseException(
        HttpStatus.NOT_FOUND,
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detail),
        null,
    )

class ChartNotFoundException : NotFoundException("Chart not found")

class ChartListNotFoundException : NotFoundException("Chart list not found")

class ArtistNotFoundException : NotFoundException("Artist not found")

class TrackNotFoundException : NotFoundException("Track not found")

class WeekNotFoundException : NotFoundException("Week not found")
