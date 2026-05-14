package com.ryangr0.fintechstarter.domain.event

import com.ryangr0.fintechstarter.domain.model.PaymentId
import java.time.Instant

data class PaymentAuthorized(
    val paymentId: PaymentId,
    val occurredAt: Instant,
)
