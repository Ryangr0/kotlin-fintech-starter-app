package com.ryangr0.fintechstarter.adapter.outbound.fraud

import com.ryangr0.fintechstarter.domain.model.Payment

/**
 * Placeholder for a coroutine-native external client.
 *
 * Do not call blocking HTTP clients from this interface without isolating them on Dispatchers.IO.
 */
interface FraudScoringClient {
    suspend fun score(payment: Payment): FraudScore
}

data class FraudScore(
    val score: Int,
    val reason: String? = null,
)
