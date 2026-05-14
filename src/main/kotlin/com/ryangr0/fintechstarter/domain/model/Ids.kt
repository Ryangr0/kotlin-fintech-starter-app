package com.ryangr0.fintechstarter.domain.model

import java.util.UUID

@JvmInline
value class PaymentId(
    val value: UUID,
) {
    companion object {
        fun new(): PaymentId = PaymentId(UUID.randomUUID())

        fun parse(value: String): PaymentId = PaymentId(UUID.fromString(value))
    }
}

@JvmInline
value class AccountId(
    val value: UUID,
) {
    companion object {
        fun parse(value: String): AccountId = AccountId(UUID.fromString(value))
    }
}

@JvmInline
value class LedgerEntryId(
    val value: UUID,
) {
    companion object {
        fun new(): LedgerEntryId = LedgerEntryId(UUID.randomUUID())
    }
}

@JvmInline
value class IdempotencyKey(
    val value: String,
) {
    init {
        require(value.length in MIN_LENGTH..MAX_LENGTH) {
            "Idempotency key must be between $MIN_LENGTH and $MAX_LENGTH characters"
        }
        require(value.all { it.isLetterOrDigit() || it in setOf('-', '_', ':', '.') }) {
            "Idempotency key contains unsupported characters"
        }
    }

    companion object {
        private const val MIN_LENGTH = 16
        private const val MAX_LENGTH = 128
    }
}
