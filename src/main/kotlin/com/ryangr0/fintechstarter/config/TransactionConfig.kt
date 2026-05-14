package com.ryangr0.fintechstarter.config

import com.ryangr0.fintechstarter.application.port.TransactionRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate

@Configuration
class TransactionConfig {
    @Bean
    fun transactionRunner(transactionManager: PlatformTransactionManager): TransactionRunner {
        val template = TransactionTemplate(transactionManager)
        return object : TransactionRunner {
            override fun <T> inTransaction(block: () -> T): T =
                template.execute { block() }
                    ?: error("Transaction callback returned null unexpectedly")
        }
    }
}
