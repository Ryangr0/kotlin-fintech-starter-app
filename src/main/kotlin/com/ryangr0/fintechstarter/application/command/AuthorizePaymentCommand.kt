package com.ryangr0.fintechstarter.application.command

import com.ryangr0.fintechstarter.domain.model.AccountId
import com.ryangr0.fintechstarter.domain.model.IdempotencyKey
import com.ryangr0.fintechstarter.domain.model.Money

data class AuthorizePaymentCommand(
    val debtor: AccountId,
    val creditor: AccountId,
    val amount: Money,
    val idempotencyKey: IdempotencyKey,
)
