package com.ryangr0.fintechstarter.adapter.inbound.http.dto

import java.time.Instant

data class ErrorResponse(
    val code: String,
    val message: String,
    val timestamp: String = Instant.now().toString(),
    val details: Map<String, String> = emptyMap(),
)
