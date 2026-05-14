# Engineering Standards

## Kotlin

- Use `val` by default.
- Avoid `!!` outside tests.
- Prefer constructor injection.
- Keep domain classes framework-free.
- Prefer value classes for identifiers and keys.
- Use sealed result types for known business outcomes.
- Avoid deeply nested `let/apply/also` chains.
- Make nullability meaningful; do not use nullable fields as a lazy default.

## Money

- Never use `Double` or `Float` for money.
- Use `BigDecimal` with explicit scale and rounding.
- Store currency next to amount.
- Reject currency mismatches explicitly.

## APIs

- Use DTOs at the boundary.
- Do not expose domain models directly as public API contracts.
- Use stable error response shape.
- Document idempotency requirements.
- Validate input at the boundary and re-check important invariants in domain code.

## Persistence

- Use migrations for all schema changes.
- Review migrations like application code.
- Avoid external calls inside database transactions.
- Make write operations idempotent where clients may retry.
- Prefer integration tests for SQL behavior.

## Testing

Minimum bar:

- Domain unit tests for invariants.
- Application tests for use cases.
- Repository tests with PostgreSQL/Testcontainers.
- API tests for validation and error responses.
- Contract tests for external API or event boundaries.

## Observability

Every production service must expose:

- health endpoint
- readiness endpoint
- Prometheus metrics
- structured logs
- correlation ID
- trace ID/span ID where tracing is enabled

Do not log:

- secrets
- raw tokens
- full account numbers
- full KYC payloads
- sensitive fraud rules
- unnecessary PII

## CI

CI should run:

- compilation
- tests
- detekt
- ktlint
- coverage report
- SBOM generation
- container build on main branch

## PR review checklist

- Does the domain model prevent invalid states?
- Are nullables justified?
- Are transaction boundaries clear?
- Are external calls isolated?
- Are migrations safe?
- Are tests meaningful?
- Are logs useful and safe?
- Is idempotency preserved?
- Is the API contract updated?
