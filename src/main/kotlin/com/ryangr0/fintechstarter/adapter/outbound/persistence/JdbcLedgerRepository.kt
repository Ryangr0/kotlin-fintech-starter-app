package com.ryangr0.fintechstarter.adapter.outbound.persistence

import com.ryangr0.fintechstarter.application.port.LedgerRepository
import com.ryangr0.fintechstarter.domain.model.LedgerDirection
import com.ryangr0.fintechstarter.domain.model.LedgerEntryId
import com.ryangr0.fintechstarter.domain.model.Payment
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.time.Clock

@Repository
class JdbcLedgerRepository(
    private val jdbc: NamedParameterJdbcTemplate,
    private val clock: Clock,
) : LedgerRepository {
    override fun appendAuthorization(payment: Payment) {
        append(payment, payment.debtor.value, LedgerDirection.DEBIT)
        append(payment, payment.creditor.value, LedgerDirection.CREDIT)
    }

    private fun append(
        payment: Payment,
        accountId: java.util.UUID,
        direction: LedgerDirection,
    ) {
        jdbc.update(
            """
            insert into ledger_entries (
                id, payment_id, account_id, amount, currency, direction, created_at
            ) values (
                :id, :paymentId, :accountId, :amount, :currency, :direction, :createdAt
            )
            """.trimIndent(),
            mapOf(
                "id" to LedgerEntryId.new().value,
                "paymentId" to payment.id.value,
                "accountId" to accountId,
                "amount" to payment.amount.amount,
                "currency" to payment.amount.currency.value,
                "direction" to direction.name,
                "createdAt" to Timestamp.from(clock.instant()),
            ),
        )
    }
}
