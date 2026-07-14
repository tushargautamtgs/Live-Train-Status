package com.trainstatus.app.controller

import com.trainstatus.app.dto.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.client.HttpClientErrorException

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(HttpClientErrorException.Forbidden::class)
    fun handleForbidden(ex: HttpClientErrorException.Forbidden): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_GATEWAY)
            .body(ErrorResponse("Train status API rejected the request (403). Your RapidAPI key likely isn't subscribed to this API yet — check the API's page on RapidAPI and subscribe to a plan."))
    }

    @ExceptionHandler(HttpClientErrorException.Unauthorized::class)
    fun handleUnauthorized(ex: HttpClientErrorException.Unauthorized): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_GATEWAY)
            .body(ErrorResponse("Train status API rejected the request (401). Check that RAPIDAPI_KEY is set correctly in your run configuration."))
    }

    @ExceptionHandler(HttpClientErrorException.NotFound::class)
    fun handleNotFound(ex: HttpClientErrorException.NotFound): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse("No data found for that train number and date."))
    }

    @ExceptionHandler(HttpClientErrorException::class)
    fun handleClientError(ex: HttpClientErrorException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_GATEWAY)
            .body(ErrorResponse("Train status API returned an error: ${ex.statusCode} ${ex.statusText}"))
    }

    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalState(ex: IllegalStateException): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.BAD_GATEWAY)
            .body(ErrorResponse(ex.message ?: "Train status API returned no usable data."))
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ResponseEntity<ErrorResponse> {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse("Something went wrong: ${ex.message}"))
    }
}
