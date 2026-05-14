package com.ryangr0.fintechstarter.domain.model

import java.time.Instant

enum class LedgerDirection {
    DEBIT,
    CREDIT,
}

data class LedgerEntry(
    val id: LedgerEntryId,
    val paymentId: PaymentId,
    val accountId: AccountId,
    val amount: Money,
    val direction: LedgerDirection,
    val createdAt: Instant,
)
