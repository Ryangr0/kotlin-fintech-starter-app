# Kotlin Fintech Starter

A production-oriented Kotlin/JVM starter project for a fintech backend service.

It is intentionally opinionated:

- Kotlin/JVM with Spring Boot
- Explicit SQL through Spring JDBC
- PostgreSQL and Flyway migrations
- Hexagonal-ish package structure: `domain`, `application`, `adapter`, `config`
- Idempotent payment authorization endpoint
- Ledger-entry persistence model
- Actuator health and Prometheus metrics
- Docker, Compose, Helm, GitHub Actions
- Kotlin desktop client app for exercising the backend API
- detekt, ktlint, Kover, CycloneDX SBOM
- ADRs, runbook, engineering standards, and roadmap

## Why this project exists

This is designed as a Kotlin ramp-up and platform ownership template. It gives you a codebase you can extend while learning the language, and it gives a fintech company an immediately recognizable structure for production services.

## Requirements

- JDK 21
- Docker and Docker Compose
- PostgreSQL client optional

## Quick start

```bash
make db-up
make build
make run
```

Create a payment:

```bash
curl -i -X POST http://localhost:8080/payments \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: demo-key-12345678' \
  -d '{
    "debtorAccountId": "11111111-1111-1111-1111-111111111111",
    "creditorAccountId": "22222222-2222-2222-2222-222222222222",
    "amount": "10.00",
    "currency": "EUR"
  }'
```

Repeat the same request with the same idempotency key. The response should include:

```text
Idempotent-Replay: true
```

## Kotlin desktop client

Run the backend first, then launch the client app:

```bash
make client-run
```

The client lives in `apps/desktop-client` and can check backend health, create idempotent payments, and fetch payments by ID. See [`docs/CLIENT_APP.md`](docs/CLIENT_APP.md).

## Local observability stack

```bash
docker compose up --build
```

The Dockerfile is multi-stage, so Compose can build the application image even if you only have Docker locally.

Services:

- App: <http://localhost:8080>
- Health: <http://localhost:8080/actuator/health>
- Prometheus metrics: <http://localhost:8080/actuator/prometheus>
- Prometheus: <http://localhost:9090>
- Grafana: <http://localhost:3000> with `admin` / `admin`

## Project layout

```text
src/main/kotlin/com/ryangr0/fintechstarter
  domain/       Pure domain model and events
  application/  Use cases, ports, transaction boundary
  adapter/      HTTP, persistence, external systems
  config/       Spring wiring
apps/desktop-client
  Kotlin/JVM desktop client for the backend API
src/main/resources/db/migration
  Flyway migrations
docs
  Architecture, standards, ADRs, roadmap, runbooks
deploy/helm
  Kubernetes deployment scaffold
observability
  Prometheus and OpenTelemetry collector config
```

## Main learning targets

1. Kotlin language: value classes, data classes, null-safety, sealed results, immutable modeling.
2. Backend: Spring Boot, validation, JDBC, transactions, Flyway.
3. Fintech: money, idempotency, ledger entries, auditability.
4. DevOps: CI, SBOM, Docker, Helm, health checks, metrics.
5. Engineering leadership: ADRs, standards, roadmap, runbook.

## Next extensions

See [`docs/ROADMAP.md`](docs/ROADMAP.md) and [`docs/CLIENT_APP.md`](docs/CLIENT_APP.md).
