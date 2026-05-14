package com.ryangr0.fintechstarter.client.api

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import java.math.BigDecimal
import java.util.Currency
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class PaymentsApiClient(
    baseUrl: String,
    private val http: HttpClient = createPlatformHttpClient(),
) {
    private val normalizedBaseUrl = baseUrl.ensureTrailingSlash()

    suspend fun health(): ApiCallResult<String> {
        val response = http.get(endpoint("actuator/health"))
        val body = response.bodyAsText()
        return if (response.status.value in 200..299) {
            ApiCallResult.Success(
                value = body,
                statusCode = response.status.value,
                headers = response.headers.asLowercaseMap(),
            )
        } else {
            failureFromResponse(response.status.value, body)
        }
    }

    suspend fun createPayment(
        request: CreatePaymentRequest,
        idempotencyKey: String,
    ): ApiCallResult<PaymentResponse> {
        val normalizedRequest = request.normalized()
        val validationError = validateCreatePaymentRequest(normalizedRequest, idempotencyKey)
        if (validationError != null) {
            return ApiCallResult.Failure(validationError)
        }

        val response = http.post(endpoint("payments")) {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Accept, ContentType.Application.Json)
            header("Idempotency-Key", idempotencyKey)
            setBody(normalizedRequest)
        }
        val body = response.bodyAsText()

        return if (response.status.value in 200..299) {
            ApiCallResult.Success(
                value = networkJson.decodeFromString(PaymentResponse.serializer(), body),
                statusCode = response.status.value,
                headers = response.headers.asLowercaseMap(),
            )
        } else {
            failureFromResponse(response.status.value, body)
        }
    }

    suspend fun getPayment(paymentId: String): ApiCallResult<PaymentResponse> {
        val normalizedPaymentId = paymentId.trim()
        if (normalizedPaymentId.isBlank()) {
            return ApiCallResult.Failure("Payment ID is required before fetching a payment.")
        }
        if (!normalizedPaymentId.isUuid()) {
            return ApiCallResult.Failure("Payment ID must be a valid UUID.")
        }

        val response = http.get(endpoint("payments/$normalizedPaymentId")) {
            header(HttpHeaders.Accept, ContentType.Application.Json)
        }
        val body = response.bodyAsText()

        return if (response.status.value in 200..299) {
            ApiCallResult.Success(
                value = networkJson.decodeFromString(PaymentResponse.serializer(), body),
                statusCode = response.status.value,
                headers = response.headers.asLowercaseMap(),
            )
        } else {
            failureFromResponse(response.status.value, body)
        }
    }

    private fun validateCreatePaymentRequest(request: CreatePaymentRequest, idempotencyKey: String): String? {
        if (idempotencyKey.isBlank()) {
            return "Idempotency key is required before creating a payment."
        }
        if (!request.debtorAccountId.isUuid()) {
            return "Debtor account ID must be a valid UUID."
        }
        if (!request.creditorAccountId.isUuid()) {
            return "Creditor account ID must be a valid UUID."
        }
        if (request.debtorAccountId == request.creditorAccountId) {
            return "Debtor and creditor account IDs must be different."
        }
        if (!request.amount.isPositiveMoneyAmount()) {
            return "Amount must be greater than zero."
        }
        if (!request.currency.isIsoCurrencyCode()) {
            return "Currency must be a valid ISO 4217 code."
        }
        return null
    }

    private fun endpoint(path: String): String = "$normalizedBaseUrl$path"

    private fun failureFromResponse(
        statusCode: Int,
        body: String,
    ): ApiCallResult.Failure {
        val parsed = body.parseErrorResponse()
        return ApiCallResult.Failure(
            message = parsed?.message ?: "Backend returned HTTP $statusCode.",
            statusCode = statusCode,
            body = body,
            errorCode = parsed?.code,
            details = parsed?.details ?: emptyMap(),
        )
    }
}

internal val networkJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    prettyPrint = false
}

internal fun createPlatformHttpClient(): HttpClient = HttpClient(platformHttpEngine()) {
    expectSuccess = false
    install(ContentNegotiation) {
        json(networkJson)
    }
}

expect fun platformHttpEngine(): io.ktor.client.engine.HttpClientEngineFactory<*>

private fun CreatePaymentRequest.normalized(): CreatePaymentRequest = CreatePaymentRequest(
    debtorAccountId = debtorAccountId.trim(),
    creditorAccountId = creditorAccountId.trim(),
    amount = amount.trim(),
    currency = currency.trim().uppercase(),
)

private fun Map<String, List<String>>.withLowercaseKeys(): Map<String, List<String>> =
    entries.associate { entry ->
        entry.key.lowercase() to entry.value
    }

private fun io.ktor.http.Headers.asLowercaseMap(): Map<String, List<String>> =
    entries().associate { entry ->
        entry.key.lowercase() to entry.value
    }.withLowercaseKeys()

private fun String.ensureTrailingSlash(): String = if (endsWith('/')) this else "$this/"

private fun String.isUuid(): Boolean {
    val uuidPattern = Regex(
        pattern = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$",
    )
    return uuidPattern.matches(trim())
}

private fun String.isPositiveMoneyAmount(): Boolean = try {
    BigDecimal(trim()) > BigDecimal.ZERO
} catch (_: NumberFormatException) {
    false
}

private fun String.isIsoCurrencyCode(): Boolean = try {
    Currency.getInstance(trim().uppercase())
    true
} catch (_: IllegalArgumentException) {
    false
}

private fun String.parseErrorResponse(): ErrorResponse? = try {
    networkJson.decodeFromString(ErrorResponse.serializer(), this)
} catch (_: SerializationException) {
    null
}