package com.ryangr0.fintechstarter.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Currency

@JvmInline
value class CurrencyCode(
    val value: String,
) {
    init {
        Currency.getInstance(value)
    }

    fun toCurrency(): Currency = Currency.getInstance(value)
}

data class Money(
    val amount: BigDecimal,
    val currency: CurrencyCode,
) : Comparable<Money> {
    init {
        require(amount.scale() <= fractionDigits()) {
            "Amount scale ${amount.scale()} exceeds ${fractionDigits()} for ${currency.value}"
        }
    }

    fun requirePositive(): Money =
        apply {
            require(amount > BigDecimal.ZERO) { "Amount must be positive" }
        }

    operator fun plus(other: Money): Money {
        requireSameCurrency(other)
        return copy(amount = amount + other.amount)
    }

    operator fun minus(other: Money): Money {
        requireSameCurrency(other)
        return copy(amount = amount - other.amount)
    }

    override fun compareTo(other: Money): Int {
        requireSameCurrency(other)
        return amount.compareTo(other.amount)
    }

    private fun requireSameCurrency(other: Money) {
        require(currency == other.currency) {
            "Currency mismatch: ${currency.value} != ${other.currency.value}"
        }
    }

    private fun fractionDigits(): Int = currency.toCurrency().defaultFractionDigits.coerceAtLeast(0)

    companion object {
        fun of(
            value: String,
            currency: String,
        ): Money {
            val code = CurrencyCode(currency.uppercase())
            val normalized =
                BigDecimal(value).setScale(
                    code.toCurrency().defaultFractionDigits.coerceAtLeast(0),
                    RoundingMode.UNNECESSARY,
                )
            return Money(normalized, code)
        }
    }
}
