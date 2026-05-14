package com.ryangr0.fintechstarter.application.port

import com.ryangr0.fintechstarter.domain.model.Payment

interface LedgerRepository {
    fun appendAuthorization(payment: Payment)
}
