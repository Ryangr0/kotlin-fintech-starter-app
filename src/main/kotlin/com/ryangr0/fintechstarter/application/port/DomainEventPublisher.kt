package com.ryangr0.fintechstarter.application.port

interface DomainEventPublisher {
    fun publish(event: Any)
}
