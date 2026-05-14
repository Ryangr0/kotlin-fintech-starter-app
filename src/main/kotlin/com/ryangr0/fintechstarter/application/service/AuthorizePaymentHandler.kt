package com.ryangr0.fintechstarter.application.service

import com.ryangr0.fintechstarter.application.command.AuthorizePaymentCommand
import com.ryangr0.fintechstarter.application.port.DomainEventPublisher
import com.ryangr0.fintechstarter.application.port.LedgerRepository
import com.ryangr0.fintechstarter.application.port.PaymentRepository
import com.ryangr0.fintechstarter.application.port.TransactionRunner
import com.ryangr0.fintechstarter.application.result.AuthorizePaymentResult
import com.ryangr0.fintechstarter.domain.event.PaymentAuthorized
import com.ryangr0.fintechstarter.domain.model.Payment
import org.springframework.stereotype.Service
import java.time.Clock

@Service
class AuthorizePaymentHandler(
    private val payments: PaymentRepository,
    private val ledger: LedgerRepository,
    private val events: DomainEventPublisher,
    private val transactions: TransactionRunner,
    private val clock: Clock,
) {
    fun handle(command: AuthorizePaymentCommand): AuthorizePaymentResult =
        transactions.inTransaction {
            val existing = payments.findByIdempotencyKey(command.idempotencyKey)
            if (existing != null) {
                return@inTransaction AuthorizePaymentResult.Duplicate(existing)
            }

            val now = clock.instant()
            val requested =
                Payment.request(
                    debtor = command.debtor,
                    creditor = command.creditor,
                    amount = command.amount,
                    now = now,
                )

            val inserted = payments.insert(requested, command.idempotencyKey)
            val authorized = inserted.authorize(clock.instant())

            payments.update(authorized)
            ledger.appendAuthorization(authorized)
            events.publish(PaymentAuthorized(authorized.id, clock.instant()))

            AuthorizePaymentResult.Authorized(authorized)
        }
}
