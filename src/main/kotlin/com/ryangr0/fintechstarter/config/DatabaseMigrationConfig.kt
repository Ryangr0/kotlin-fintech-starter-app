package com.ryangr0.fintechstarter.config

import org.flywaydb.core.Flyway
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import javax.sql.DataSource

@Configuration
@ConditionalOnProperty(prefix = "spring.flyway", name = ["enabled"], havingValue = "true", matchIfMissing = true)
class DatabaseMigrationConfig {
    @Bean
    fun databaseMigrationRunner(dataSource: DataSource): ApplicationRunner =
        ApplicationRunner {
            Flyway
                .configure()
                .dataSource(dataSource)
                .load()
                .migrate()
        }
}
