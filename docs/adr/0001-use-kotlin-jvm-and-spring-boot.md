# ADR 0001: Use Kotlin/JVM and Spring Boot

## Status

Accepted

## Context

The service should be accessible to JVM backend developers, integrate well with enterprise infrastructure, and support fintech-grade operational requirements.

## Decision

Use Kotlin/JVM with Spring Boot for the first service template.

## Consequences

Positive:

- Strong ecosystem and hiring pool.
- Excellent observability and data integration.
- Good fit for Kubernetes services.
- Kotlin gives stronger domain modeling than typical Java code.

Negative:

- Spring annotations can leak into architecture if boundaries are not enforced.
- Kotlin final classes and framework proxying require awareness.
- Build tooling must be standardized early.
