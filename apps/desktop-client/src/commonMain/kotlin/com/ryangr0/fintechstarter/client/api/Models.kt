package com.ryangr0.fintechstarter.client.api

import kotlinx.serialization.Serializable

@Serializable
data class CreatePaymentRequest(
    val debtorAccountId: String,
    val creditorAccountId: String,
    val amount: String,
    val currency: String,
)

@Serializable
data class PaymentResponse(
    val id: String,
    val debtorAccountId: String,
    val creditorAccountId: String,
    val amount: String,
    val currency: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
data class ErrorResponse(
    val code: String,
    val message: String,
    val timestamp: String? = null,
    val details: Map<String, String> = emptyMap(),
)

sealed interface ApiCallResult<out T> {
    data class Success<T>(
        val value: T,
        val statusCode: Int,
        val headers: Map<String, List<String>>,
    ) : ApiCallResult<T>

    data class Failure(
        val message: String,
        val statusCode: Int? = null,
        val body: String? = null,
        val errorCode: String? = null,
        val details: Map<String, String> = emptyMap(),
        val cause: Throwable? = null,
    ) : ApiCallResult<Nothing>
}
