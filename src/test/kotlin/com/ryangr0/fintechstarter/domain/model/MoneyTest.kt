package com.ryangr0.fintechstarter.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class MoneyTest {
    @Test
    fun `adds money in the same currency`() {
        val result = Money.of("10.00", "EUR") + Money.of("2.50", "EUR")

        assertEquals("12.50", result.amount.toPlainString())
        assertEquals("EUR", result.currency.value)
    }

    @Test
    fun `rejects currency mismatch`() {
        assertThrows(IllegalArgumentException::class.java) {
            Money.of("10.00", "EUR") + Money.of("2.50", "USD")
        }
    }
}
