package com.ryangr0.fintechstarter.adapter.inbound.http

import com.ryangr0.fintechstarter.adapter.inbound.http.dto.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(IllegalArgumentException::class)
    fun illegalArgument(exception: IllegalArgumentException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(
                ErrorResponse(
                    code = "bad_request",
                    message = exception.message ?: "Invalid request",
                ),
            )

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validation(exception: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val details =
            exception.bindingResult.fieldErrors.associate { error ->
                error.field to (error.defaultMessage ?: "invalid")
            }
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(
                ErrorResponse(
                    code = "validation_failed",
                    message = "Request validation failed",
                    details = details,
                ),
            )
    }
}
