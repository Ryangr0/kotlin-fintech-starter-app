# Roadmap

This roadmap is written for a developer taking ownership of Kotlin in a fintech environment.

## Phase 0: First working baseline

Target: 1 to 2 days.

- [x] Kotlin/Spring Boot skeleton
- [x] PostgreSQL and Flyway
- [x] Payment creation endpoint
- [x] Idempotency key behavior
- [x] Ledger entry writes
- [x] Unit tests
- [x] Docker Compose
- [x] Basic Helm chart
- [x] CI workflow
- [x] SBOM generation

## Phase 1: Kotlin fluency

Target: first week.

- [ ] Add explicit domain tests for invalid states
- [ ] Add more value classes: `CorrelationId`, `TenantId`, `ExternalProviderId`
- [ ] Replace string error codes with sealed error types
- [ ] Add examples of safe nullable handling at the HTTP boundary
- [ ] Add a coroutine-based external risk/fraud client implementation
- [ ] Add test builders and Kotlin DSL-style fixtures
- [ ] Add an `ARCHITECTURE_TESTING.md` note about what belongs in each package

## Phase 2: Production persistence

Target: weeks 2 to 4.

- [ ] Add outbox table and publisher job
- [ ] Add optimistic locking to `payments`
- [ ] Add reconciliation table and status model
- [ ] Add settlement batch aggregate
- [ ] Add account balance projection
- [ ] Add database integration tests with Testcontainers
- [ ] Add migration rollback policy
- [ ] Decide whether this service should use JDBC, jOOQ, Spring Data JDBC, or JPA

## Phase 3: API and contracts

Target: weeks 2 to 5.

- [ ] Generate OpenAPI from code or enforce code from OpenAPI
- [ ] Add RFC 7807-style problem responses
- [ ] Add API versioning policy
- [ ] Add Pact or Spring Cloud Contract tests
- [ ] Add webhook receiver example
- [ ] Add idempotency behavior to OpenAPI docs
- [ ] Add event schema documentation with AsyncAPI

## Phase 4: Observability and operations

Target: weeks 3 to 6.

- [ ] Add JSON logging
- [ ] Add correlation ID filter
- [ ] Add trace/span IDs to logs
- [ ] Add OpenTelemetry Java agent configuration
- [ ] Add Grafana dashboard JSON
- [ ] Add SLOs: latency, error rate, payment authorization success rate
- [ ] Add alerts for DB failures, latency, high 5xx rate, outbox lag
- [ ] Add incident runbook for duplicate payment reports

## Phase 5: Security and compliance posture

Target: weeks 4 to 8.

- [ ] Add secret scanning
- [ ] Add dependency lockfiles
- [ ] Add container image scanning
- [ ] Add SLSA/provenance notes
- [ ] Add audit log table
- [ ] Add PII classification guide
- [ ] Add threat model document
- [ ] Add authorization layer and policy tests

## Phase 6: Platform template extraction

Target: weeks 6 to 12.

- [ ] Extract Gradle convention plugins into `build-logic`
- [ ] Create a reusable service template
- [ ] Create common modules for error handling, observability, idempotency, and testing
- [ ] Create GitHub repository ruleset recommendations
- [ ] Create service onboarding checklist
- [ ] Create coding standards and PR review checklist
- [ ] Add Backstage catalog descriptor

## Personal 30/60/90 plan

### First 30 days

Become productive in Kotlin and trusted on implementation details.

Deliverables:

- Make this starter run cleanly on your machine.
- Add one real feature end-to-end.
- Add Testcontainers integration tests.
- Write one ADR about persistence strategy.
- Write one ADR about idempotency.
- Produce a service CI/CD checklist.

### First 60 days

Become the person who can shape the Kotlin service standard.

Deliverables:

- Service template with CI, quality gates, Docker, Helm, observability.
- Error-handling and API standards.
- First production dashboard.
- Dependency update policy.
- SBOM/release artifact policy.
- PR review checklist.

### First 90 days

Become credible as the Kotlin platform owner.

Deliverables:

- Extract common platform libraries or Gradle conventions.
- Add outbox/eventing standard.
- Add security baseline.
- Add incident runbooks.
- Add architecture decision log.
- Lead a Kotlin/service-design knowledge-sharing session.

## Client application roadmap

### Client Phase 1 — Kotlin desktop MVP

- [x] Add a Kotlin/JVM desktop app in `composeApp/desktop-client`.
- [x] Call backend health endpoint.
- [x] Create payments with an `Idempotency-Key` header.
- [x] Fetch payment by ID.
- [x] Document manual backend/client flow.

### Client Phase 2 — API contract hardening

- [ ] Generate a typed client from `docs/api/openapi.yaml`.
- [x] Replace manual JSON with generated serialization or Ktor Client + `kotlinx.serialization`.
- [x] Share request/response models through a dedicated Kotlin module.
- [x] Add client tests around idempotency replay and error rendering.
- [ ] Add a staging backend profile.

### Client Phase 3 — Product-grade UI

- [ ] Add payment list/search.
- [ ] Add payment detail screen.
- [ ] Add authentication and secure token handling.
- [ ] Add correlation ID display for support/debugging.
- [ ] Add audit/event timeline views.

### Client Phase 4 — Multiplatform expansion

- [x] Evaluate Compose Multiplatform for desktop/mobile shared UI.
- [x] Add Android target if mobile is required.
- [ ] Add platform-specific secure storage.
- [ ] Add release packaging/signing pipeline.
