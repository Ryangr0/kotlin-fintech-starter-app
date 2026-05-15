# Architecture

## Shape

The service uses a pragmatic hexagonal architecture:

```text
HTTP / persistence / messaging adapters
              ↓
application use cases and ports
              ↓
domain model and policies
```

Dependencies should point inward. Domain code should not depend on Spring, JDBC, HTTP, Kafka, or serialization details.

## Domain

The domain package contains money, IDs, payment state, ledger entries, and domain events.

Rules:

- Prefer `val` and immutable models.
- Use value classes for IDs and keys.
- Use sealed interfaces for closed result sets.
- Do not use framework annotations in domain code.
- Do not use floating point for money.

## Application

The application layer owns use cases and transaction boundaries.

Rules:

- One handler per business use case.
- Use ports for persistence, messaging, and external systems.
- Keep external HTTP calls outside database transactions unless there is a deliberate reason.
- Use typed results for expected business outcomes.

## Adapters

Adapters translate between the outside world and application/domain code.

Examples:

- HTTP controller maps JSON DTOs to commands.
- JDBC repository maps SQL rows to domain models.
- Event publisher maps domain events to Kafka/outbox records.

## Persistence strategy

This starter uses explicit SQL via Spring JDBC because fintech systems benefit from visible persistence behavior. ORM is not forbidden, but it must be a conscious decision.

Preferred future options:

1. Keep Spring JDBC for simple services.
2. Use jOOQ for type-safe SQL-heavy services.
3. Use Spring Data JDBC for aggregate-oriented persistence.
4. Use JPA only when the team accepts proxy/lazy-loading/ORM complexity.

## Idempotency

Payment creation requires `Idempotency-Key`.

Behavior:

- First request inserts payment and stores key.
- Repeated request with same key returns existing payment.
- The database unique constraint is the source of truth.

Future improvement:

- Store normalized request hash.
- Reject same key with different body.
- Store response payload/status for exact replay.

## Ledger model

Authorization currently writes two ledger entries:

- debtor account: `DEBIT`
- creditor account: `CREDIT`

Future improvement:

- Add balanced-entry invariant checks.
- Add account balance projections.
- Add reconciliation and settlement states.

## Client app

The repository includes `composeApp/desktop-client`, a Kotlin/JVM desktop client that talks to the backend over HTTP.

Current client boundaries:

```text
desktop-client ui -> desktop-client api -> backend HTTP API -> application service -> domain -> persistence
```

The client is intentionally outside the Spring Boot process. That keeps the API contract honest: the UI can only use the backend through the same HTTP interface that another consumer would use.

Initial endpoints:

- `GET /actuator/health`
- `POST /payments`
- `GET /payments/{id}`

The next architectural step is to extract or generate a typed API client from `docs/api/openapi.yaml` so desktop, Android, and future UI targets share the same contract.
