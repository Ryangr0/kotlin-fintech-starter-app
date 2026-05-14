package com.ryangr0.fintechstarter.adapter.inbound.http

import com.ryangr0.fintechstarter.adapter.inbound.http.dto.CreatePaymentRequest
import com.ryangr0.fintechstarter.adapter.inbound.http.dto.PaymentResponse
import com.ryangr0.fintechstarter.application.command.AuthorizePaymentCommand
import com.ryangr0.fintechstarter.application.result.AuthorizePaymentResult
import com.ryangr0.fintechstarter.application.service.AuthorizePaymentHandler
import com.ryangr0.fintechstarter.application.service.GetPaymentQuery
import com.ryangr0.fintechstarter.domain.model.AccountId
import com.ryangr0.fintechstarter.domain.model.IdempotencyKey
import com.ryangr0.fintechstarter.domain.model.Money
import com.ryangr0.fintechstarter.domain.model.PaymentId
import jakarta.validation.Valid
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/payments")
class PaymentController(
    private val authorizePayment: AuthorizePaymentHandler,
    private val getPayment: GetPaymentQuery,
) {
    @PostMapping
    fun create(
        @RequestHeader("Idempotency-Key", required = false) idempotencyKey: String?,
        @Valid @RequestBody request: CreatePaymentRequest,
    ): ResponseEntity<PaymentResponse> {
        require(!idempotencyKey.isNullOrBlank()) { "Idempotency-Key header is required" }

        val command =
            AuthorizePaymentCommand(
                debtor = AccountId.parse(request.debtorAccountId),
                creditor = AccountId.parse(request.creditorAccountId),
                amount = Money.of(request.amount, request.currency),
                idempotencyKey = IdempotencyKey(idempotencyKey),
            )

        return when (val result = authorizePayment.handle(command)) {
            is AuthorizePaymentResult.Authorized ->
                ResponseEntity
                    .status(HttpStatus.CREATED)
                    .header(HttpHeaders.LOCATION, "/payments/${result.payment.id.value}")
                    .body(PaymentResponse.from(result.payment))

            is AuthorizePaymentResult.Duplicate ->
                ResponseEntity
                    .status(HttpStatus.OK)
                    .header("Idempotent-Replay", "true")
                    .body(PaymentResponse.from(result.payment))

            is AuthorizePaymentResult.Declined ->
                ResponseEntity
                    .status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .build()
        }
    }

    @GetMapping("/{id}")
    fun get(
        @PathVariable id: String,
    ): ResponseEntity<PaymentResponse> {
        val payment = getPayment.get(PaymentId.parse(id)) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(PaymentResponse.from(payment))
    }
}
