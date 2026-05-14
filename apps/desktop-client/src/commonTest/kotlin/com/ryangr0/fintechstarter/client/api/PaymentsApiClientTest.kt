package com.ryangr0.fintechstarter.client.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PaymentsApiClientTest {
    @Test
    fun `rejects malformed debtor account id before sending the request`() = runTest {
        val client = PaymentsApiClient(
            baseUrl = "http://localhost:8080",
            http = mockHttpClient(),
        )

        val result = client.createPayment(
            request = CreatePaymentRequest(
                debtorAccountId = "not-a-uuid",
                creditorAccountId = "22222222-2222-2222-2222-222222222222",
                amount = "10.00",
                currency = "EUR",
            ),
            idempotencyKey = "desktop-key-12345678",
        )

        val failure = assertIs<ApiCallResult.Failure>(result)
        assertEquals("Debtor account ID must be a valid UUID.", failure.message)
    }

    @Test
    fun `rejects malformed payment id before sending the request`() = runTest {
        val client = PaymentsApiClient(
            baseUrl = "http://localhost:8080",
            http = mockHttpClient(),
        )

        val result = client.getPayment("bad-id")

        val failure = assertIs<ApiCallResult.Failure>(result)
        assertEquals("Payment ID must be a valid UUID.", failure.message)
    }

    @Test
    fun `rejects non-positive amounts locally`() = runTest {
        val client = PaymentsApiClient(
            baseUrl = "http://localhost:8080",
            http = mockHttpClient(),
        )

        val result = client.createPayment(
            request = CreatePaymentRequest(
                debtorAccountId = "11111111-1111-1111-1111-111111111111",
                creditorAccountId = "22222222-2222-2222-2222-222222222222",
                amount = "0.00",
                currency = "EUR",
            ),
            idempotencyKey = "desktop-key-12345678",
        )

        val failure = assertIs<ApiCallResult.Failure>(result)
        assertEquals("Amount must be greater than zero.", failure.message)
    }

    @Test
    fun `parses backend error payloads into structured failure data`() = runTest {
        val client = PaymentsApiClient(
            baseUrl = "http://localhost:8080",
            http = mockHttpClient(
                status = HttpStatusCode.BadRequest,
                body = """
                    {
                      "code": "validation_failed",
                      "message": "Request validation failed",
                      "details": {
                        "currency": "must match ^[A-Z]{3}$",
                        "amount": "must be greater than or equal to 0.01"
                      }
                    }
                """.trimIndent(),
            ),
        )

        val result = client.createPayment(
            request = CreatePaymentRequest(
                debtorAccountId = "11111111-1111-1111-1111-111111111111",
                creditorAccountId = "22222222-2222-2222-2222-222222222222",
                amount = "10.00",
                currency = "EUR",
            ),
            idempotencyKey = "desktop-key-12345678",
        )

        val failure = assertIs<ApiCallResult.Failure>(result)
        assertEquals(400, failure.statusCode)
        assertEquals("validation_failed", failure.errorCode)
        assertEquals("Request validation failed", failure.message)
        assertEquals("must match ^[A-Z]{3}$", failure.details["currency"])
        assertEquals("must be greater than or equal to 0.01", failure.details["amount"])
        assertTrue(failure.body?.contains("validation_failed") == true)
    }

    @Test
    fun `parses successful payment payloads`() = runTest {
        val client = PaymentsApiClient(
            baseUrl = "http://localhost:8080",
            http = mockHttpClient(
                status = HttpStatusCode.Created,
                body = """
                    {
                      "id": "85c94df3-8d16-4d0f-bf36-dcb52107d968",
                      "debtorAccountId": "11111111-1111-1111-1111-111111111111",
                      "creditorAccountId": "22222222-2222-2222-2222-222222222222",
                      "amount": "10.00",
                      "currency": "EUR",
                      "status": "AUTHORIZED",
                      "createdAt": "2026-01-01T00:00:00Z",
                      "updatedAt": "2026-01-01T00:00:00Z"
                    }
                """.trimIndent(),
                extraHeaders = headersOf("Idempotent-Replay", "false"),
            ),
        )

        val result = client.getPayment("85c94df3-8d16-4d0f-bf36-dcb52107d968")

        val success = assertIs<ApiCallResult.Success<PaymentResponse>>(result)
        assertEquals("AUTHORIZED", success.value.status)
        assertEquals("10.00", success.value.amount)
    }

    private fun mockHttpClient(
        status: HttpStatusCode = HttpStatusCode.OK,
        body: String = "{}",
        extraHeaders: io.ktor.http.Headers = headersOf(),
    ): HttpClient = HttpClient(
        MockEngine { _ ->
            respond(
                content = body,
                status = status,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    ContentType.Application.Json.toString(),
                ) + extraHeaders,
            )
        },
    ) {
        expectSuccess = false
        install(ContentNegotiation) {
            json(networkJson)
        }
    }
}