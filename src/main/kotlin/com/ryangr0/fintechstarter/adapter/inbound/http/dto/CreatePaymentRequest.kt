package com.ryangr0.fintechstarter.adapter.inbound.http.dto

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

data class CreatePaymentRequest(
    @field:NotBlank
    val debtorAccountId: String,
    @field:NotBlank
    val creditorAccountId: String,
    @field:NotBlank
    @field:DecimalMin(value = "0.01")
    val amount: String,
    @field:NotBlank
    @field:Pattern(regexp = "^[A-Z]{3}$")
    val currency: String,
)
