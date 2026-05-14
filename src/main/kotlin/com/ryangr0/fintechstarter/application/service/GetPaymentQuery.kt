package com.ryangr0.fintechstarter.application.service

import com.ryangr0.fintechstarter.application.port.PaymentRepository
import com.ryangr0.fintechstarter.domain.model.Payment
import com.ryangr0.fintechstarter.domain.model.PaymentId
import org.springframework.stereotype.Service

@Service
class GetPaymentQuery(
    private val payments: PaymentRepository,
) {
    fun get(id: PaymentId): Payment? = payments.findById(id)
}
