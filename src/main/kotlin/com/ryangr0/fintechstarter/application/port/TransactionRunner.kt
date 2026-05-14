package com.ryangr0.fintechstarter.application.port

interface TransactionRunner {
    fun <T> inTransaction(block: () -> T): T
}
