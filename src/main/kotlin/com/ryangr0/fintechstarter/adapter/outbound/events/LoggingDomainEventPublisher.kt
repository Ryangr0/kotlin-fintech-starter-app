package com.ryangr0.fintechstarter.adapter.outbound.events

import com.ryangr0.fintechstarter.application.port.DomainEventPublisher
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class LoggingDomainEventPublisher : DomainEventPublisher {
    private val logger = LoggerFactory.getLogger(javaClass)

    override fun publish(event: Any) {
        logger.info("domain_event_published type={} payload={}", event::class.simpleName, event)
    }
}
