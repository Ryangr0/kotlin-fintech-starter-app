# ADR 0004: Generate SBOM in CI

## Status

Accepted

## Context

Fintech services need dependency visibility and a release artifact trail.

## Decision

Generate a CycloneDX SBOM as part of CI.

## Consequences

Positive:

- Better dependency inventory.
- Easier vulnerability response.
- Better compliance posture.

Negative:

- CI has another artifact to maintain.
- SBOMs must be retained and linked to releases to be useful.
