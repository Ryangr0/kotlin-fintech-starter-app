package com.ryangr0.fintechstarter.application.result

import com.ryangr0.fintechstarter.domain.model.Payment
import com.ryangr0.fintechstarter.domain.model.PaymentId

sealed interface AuthorizePaymentResult {
    data class Authorized(
        val payment: Payment,
    ) : AuthorizePaymentResult

    data class Duplicate(
        val payment: Payment,
    ) : AuthorizePaymentResult

    data class Declined(
        val paymentId: PaymentId,
        val reason: String,
    ) : AuthorizePaymentResult
}
