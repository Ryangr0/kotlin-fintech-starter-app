package com.ryangr0.fintechstarter.adapter.outbound.persistence

import com.ryangr0.fintechstarter.application.port.PaymentRepository
import com.ryangr0.fintechstarter.domain.model.AccountId
import com.ryangr0.fintechstarter.domain.model.CurrencyCode
import com.ryangr0.fintechstarter.domain.model.IdempotencyKey
import com.ryangr0.fintechstarter.domain.model.Money
import com.ryangr0.fintechstarter.domain.model.Payment
import com.ryangr0.fintechstarter.domain.model.PaymentId
import com.ryangr0.fintechstarter.domain.model.PaymentStatus
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.util.UUID

@Repository
class JdbcPaymentRepository(
    private val jdbc: NamedParameterJdbcTemplate,
) : PaymentRepository {
    override fun findById(id: PaymentId): Payment? =
        queryOne(
            """
            select * from payments where id = :id
            """.trimIndent(),
            mapOf("id" to id.value),
        )

    override fun findByIdempotencyKey(idempotencyKey: IdempotencyKey): Payment? =
        queryOne(
            """
            select * from payments where idempotency_key = :idempotencyKey
            """.trimIndent(),
            mapOf("idempotencyKey" to idempotencyKey.value),
        )

    override fun insert(
        payment: Payment,
        idempotencyKey: IdempotencyKey,
    ): Payment {
        jdbc.update(
            """
            insert into payments (
                id, debtor_account_id, creditor_account_id, amount, currency, status,
                idempotency_key, created_at, updated_at
            ) values (
                :id, :debtorAccountId, :creditorAccountId, :amount, :currency, :status,
                :idempotencyKey, :createdAt, :updatedAt
            )
            """.trimIndent(),
            MapSqlParameterSource()
                .addValue("id", payment.id.value)
                .addValue("debtorAccountId", payment.debtor.value)
                .addValue("creditorAccountId", payment.creditor.value)
                .addValue("amount", payment.amount.amount)
                .addValue("currency", payment.amount.currency.value)
                .addValue("status", payment.status.name)
                .addValue("idempotencyKey", idempotencyKey.value)
                .addValue("createdAt", Timestamp.from(payment.createdAt))
                .addValue("updatedAt", Timestamp.from(payment.updatedAt)),
        )
        return payment
    }

    override fun update(payment: Payment): Payment {
        jdbc.update(
            """
            update payments
            set status = :status, updated_at = :updatedAt
            where id = :id
            """.trimIndent(),
            mapOf(
                "id" to payment.id.value,
                "status" to payment.status.name,
                "updatedAt" to Timestamp.from(payment.updatedAt),
            ),
        )
        return payment
    }

    private fun queryOne(
        sql: String,
        params: Map<String, Any>,
    ): Payment? =
        try {
            jdbc.queryForObject(sql, params) { rs, _ -> rs.toPayment() }
        } catch (_: EmptyResultDataAccessException) {
            null
        }

    private fun ResultSet.toPayment(): Payment =
        Payment(
            id = PaymentId(getObject("id", UUID::class.java)),
            debtor = AccountId(getObject("debtor_account_id", UUID::class.java)),
            creditor = AccountId(getObject("creditor_account_id", UUID::class.java)),
            amount = Money(getBigDecimal("amount"), CurrencyCode(getString("currency"))),
            status = PaymentStatus.valueOf(getString("status")),
            createdAt = getTimestamp("created_at").toInstant(),
            updatedAt = getTimestamp("updated_at").toInstant(),
        )
}
