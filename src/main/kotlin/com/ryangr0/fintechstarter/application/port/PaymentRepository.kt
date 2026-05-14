package com.ryangr0.fintechstarter.application.port

import com.ryangr0.fintechstarter.domain.model.IdempotencyKey
import com.ryangr0.fintechstarter.domain.model.Payment
import com.ryangr0.fintechstarter.domain.model.PaymentId

interface PaymentRepository {
    fun findById(id: PaymentId): Payment?

    fun findByIdempotencyKey(idempotencyKey: IdempotencyKey): Payment?

    fun insert(
        payment: Payment,
        idempotencyKey: IdempotencyKey,
    ): Payment

    fun update(payment: Payment): Payment
}
