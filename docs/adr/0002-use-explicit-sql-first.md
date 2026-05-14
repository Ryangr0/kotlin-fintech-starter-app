# ADR 0002: Use explicit SQL first

## Status

Accepted

## Context

Financial systems require high confidence in persistence behavior. Hidden ORM behavior can create surprises around flushing, lazy loading, and transaction boundaries.

## Decision

Use Spring JDBC and explicit SQL in the starter.

## Consequences

Positive:

- Clear SQL behavior.
- Easy to reason about migrations and indexes.
- Good teaching path toward jOOQ.

Negative:

- More manual row mapping.
- Less automatic relationship management.
- More boilerplate than an ORM.
