package com.ryangr0.fintechstarter.domain.model

import java.time.Instant

enum class PaymentStatus {
    REQUESTED,
    AUTHORIZED,
    DECLINED,
}

data class Payment(
    val id: PaymentId,
    val debtor: AccountId,
    val creditor: AccountId,
    val amount: Money,
    val status: PaymentStatus,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    init {
        require(debtor != creditor) { "Debtor and creditor cannot be the same account" }
        amount.requirePositive()
    }

    fun authorize(now: Instant): Payment {
        require(status == PaymentStatus.REQUESTED) { "Only requested payments can be authorized" }
        return copy(status = PaymentStatus.AUTHORIZED, updatedAt = now)
    }

    fun decline(now: Instant): Payment {
        require(status == PaymentStatus.REQUESTED) { "Only requested payments can be declined" }
        return copy(status = PaymentStatus.DECLINED, updatedAt = now)
    }

    companion object {
        fun request(
            debtor: AccountId,
            creditor: AccountId,
            amount: Money,
            now: Instant,
        ): Payment =
            Payment(
                id = PaymentId.new(),
                debtor = debtor,
                creditor = creditor,
                amount = amount,
                status = PaymentStatus.REQUESTED,
                createdAt = now,
                updatedAt = now,
            )
    }
}
