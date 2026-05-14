package com.ryangr0.fintechstarter.adapter.inbound.http.dto

import com.ryangr0.fintechstarter.domain.model.Payment

data class PaymentResponse(
    val id: String,
    val debtorAccountId: String,
    val creditorAccountId: String,
    val amount: String,
    val currency: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String,
) {
    companion object {
        fun from(payment: Payment): PaymentResponse =
            PaymentResponse(
                id = payment.id.value.toString(),
                debtorAccountId = payment.debtor.value.toString(),
                creditorAccountId = payment.creditor.value.toString(),
                amount = payment.amount.amount.toPlainString(),
                currency = payment.amount.currency.value,
                status = payment.status.name,
                createdAt = payment.createdAt.toString(),
                updatedAt = payment.updatedAt.toString(),
            )
    }
}
