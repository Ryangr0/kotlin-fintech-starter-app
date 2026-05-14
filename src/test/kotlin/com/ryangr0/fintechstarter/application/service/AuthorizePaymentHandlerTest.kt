package com.ryangr0.fintechstarter.application.service

import com.ryangr0.fintechstarter.application.command.AuthorizePaymentCommand
import com.ryangr0.fintechstarter.application.port.DomainEventPublisher
import com.ryangr0.fintechstarter.application.port.LedgerRepository
import com.ryangr0.fintechstarter.application.port.PaymentRepository
import com.ryangr0.fintechstarter.application.port.TransactionRunner
import com.ryangr0.fintechstarter.application.result.AuthorizePaymentResult
import com.ryangr0.fintechstarter.domain.model.AccountId
import com.ryangr0.fintechstarter.domain.model.IdempotencyKey
import com.ryangr0.fintechstarter.domain.model.Money
import com.ryangr0.fintechstarter.domain.model.Payment
import com.ryangr0.fintechstarter.domain.model.PaymentId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID

class AuthorizePaymentHandlerTest {
    private val repository = InMemoryPaymentRepository()
    private val ledger = RecordingLedgerRepository()
    private val events = RecordingDomainEventPublisher()
    private val handler =
        AuthorizePaymentHandler(
            payments = repository,
            ledger = ledger,
            events = events,
            transactions =
                object : TransactionRunner {
                    override fun <T> inTransaction(block: () -> T): T = block()
                },
            clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC),
        )

    @Test
    fun `authorizes payment and appends ledger entries`() {
        val result = handler.handle(command())

        assertTrue(result is AuthorizePaymentResult.Authorized)
        assertEquals(1, ledger.authorizedPayments.size)
        assertEquals(1, events.published.size)
    }

    @Test
    fun `returns duplicate for repeated idempotency key`() {
        handler.handle(command())
        val result = handler.handle(command())

        assertTrue(result is AuthorizePaymentResult.Duplicate)
        assertEquals(1, ledger.authorizedPayments.size)
    }

    private fun command(): AuthorizePaymentCommand =
        AuthorizePaymentCommand(
            debtor = AccountId(UUID.fromString("11111111-1111-1111-1111-111111111111")),
            creditor = AccountId(UUID.fromString("22222222-2222-2222-2222-222222222222")),
            amount = Money.of("10.00", "EUR"),
            idempotencyKey = IdempotencyKey("demo-key-12345678"),
        )
}

private class InMemoryPaymentRepository : PaymentRepository {
    private val byId = linkedMapOf<PaymentId, Payment>()
    private val idempotency = linkedMapOf<IdempotencyKey, PaymentId>()

    override fun findById(id: PaymentId): Payment? = byId[id]

    override fun findByIdempotencyKey(idempotencyKey: IdempotencyKey): Payment? =
        idempotency[idempotencyKey]
            ?.let(byId::get)

    override fun insert(
        payment: Payment,
        idempotencyKey: IdempotencyKey,
    ): Payment {
        byId[payment.id] = payment
        idempotency[idempotencyKey] = payment.id
        return payment
    }

    override fun update(payment: Payment): Payment {
        byId[payment.id] = payment
        return payment
    }
}

private class RecordingLedgerRepository : LedgerRepository {
    val authorizedPayments = mutableListOf<Payment>()

    override fun appendAuthorization(payment: Payment) {
        authorizedPayments.add(payment)
    }
}

private class RecordingDomainEventPublisher : DomainEventPublisher {
    val published = mutableListOf<Any>()

    override fun publish(event: Any) {
        published.add(event)
    }
}
