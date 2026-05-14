# ADR 0003: Require idempotency for payment writes

## Status

Accepted

## Context

Payment clients retry. Networks fail. Users double-click. Providers send duplicate webhooks. Financial write operations must be safe under retries.

## Decision

Require an `Idempotency-Key` header for payment creation.

## Consequences

Positive:

- Reduces duplicate payment risk.
- Makes retry behavior explicit.
- Gives support and incident response a reliable lookup key.

Negative:

- Requires database uniqueness and careful request-hash handling.
- Needs clear client documentation.

## Follow-up

Add request body hashing so the same key with different payload is rejected.
