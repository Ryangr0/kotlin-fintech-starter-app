# Ecosystem Graph

> Legend: items without a label are **implemented**. Items marked **(planned)** are on the roadmap. Items marked **(expansion)** are logical next additions not yet on the roadmap.

```mermaid
graph TD

  %% ── Client Applications ──────────────────────────────────────────────
  subgraph CLIENTS["Client Applications"]
    subgraph CMP["Compose Multiplatform — composeApp/desktop-client"]
      COMMON["commonMain\nShared UI · ViewModel · Validation"]
      DESKTOP["desktopMain\nJVM Desktop · localhost:8080"]
      DROID["androidMain\nAndroid · 10.0.2.2:8080"]
    end
    KTOR["Ktor HTTP Client\nkotlinx.serialization"]
    COMMON --> DESKTOP
    COMMON --> DROID
    COMMON --- KTOR
  end

  %% ── Backend Service ──────────────────────────────────────────────────
  subgraph BACKEND["Backend Service — Spring Boot / Kotlin JVM"]

    subgraph ADAPT["Adapters"]
      HTTPA["HTTP Controller\nSpring MVC · DTO mapping"]
      JDBCA["JDBC Repository\nSpring JDBC · explicit SQL"]
      OUTBOXA["Outbox Publisher (planned)"]
      RISKA["Risk/Fraud Client\nCoroutines (planned)"]
    end

    subgraph APPLN["Application Layer"]
      UC["Use Cases / Handlers\nTransaction Boundaries"]
      PRTS["Ports\nPersistence · Messaging · External"]
    end

    subgraph DOM["Domain Layer — framework-free"]
      PAY["Payment\nPaymentId · IdempotencyKey"]
      LED["LedgerEntry\nDEBIT · CREDIT"]
      MON["Money\nBigDecimal + ISO Currency"]
      EVT["Domain Events"]
      SLD["Sealed Result Types\nTyped business outcomes"]
      VC["Value Classes\nCorrelationId · TenantId (planned)"]
    end

    HTTPA --> UC
    UC --> PRTS
    PRTS --> JDBCA
    PRTS --> OUTBOXA
    UC --> PAY
    UC --> LED
    PAY --> MON
    LED --> MON
    UC --> EVT
    EVT --> OUTBOXA
  end

  %% ── Persistence ──────────────────────────────────────────────────────
  subgraph PERSIST["Persistence"]
    PG[("PostgreSQL")]
    FLY["Flyway Migrations"]
    OTBL["Outbox Table (planned)"]
    RECTBL["Reconciliation Table (planned)"]
    AUDTBL["Audit Log Table (planned)"]
    BALTBL["Account Balance Projection (planned)"]
    FLY --> PG
    OTBL --> PG
    RECTBL --> PG
    AUDTBL --> PG
    BALTBL --> PG
  end

  %% ── API Contract ─────────────────────────────────────────────────────
  subgraph APICON["API Contract"]
    OAS["OpenAPI Spec\ndocs/api/openapi.yaml"]
    IDEM["Idempotency-Key\nHeader + DB Constraint"]
    P7807["RFC 7807 Problem Responses (planned)"]
    VER["API Versioning Policy (planned)"]
    PACT["Pact / Spring Cloud Contract (planned)"]
    WH["Webhook Receiver (planned)"]
    ASYNC["AsyncAPI Event Schemas (planned)"]
  end

  %% ── Infrastructure ───────────────────────────────────────────────────
  subgraph INFRA["Infrastructure"]
    DOCK["Docker\nMulti-stage Build"]
    DCOMP["Docker Compose\nLocal Stack"]
    HELM["Helm Chart\ndeploy/helm"]
    K8S["Kubernetes"]
    DOCK --> DCOMP
    DOCK --> K8S
    HELM --> K8S
  end

  %% ── Observability ────────────────────────────────────────────────────
  subgraph OBS["Observability"]
    ACT["Spring Actuator\nhealth · readiness · prometheus"]
    PROM["Prometheus :9090"]
    GRF["Grafana :3000"]
    OTEL["OpenTelemetry Agent (planned)"]
    JSONL["JSON Structured Logging (planned)"]
    CORR["Correlation ID Filter (planned)"]
    SLO["SLOs: latency · error rate · auth success (planned)"]
    ALRT["Alerts: DB · latency · 5xx · outbox lag (planned)"]
    RBK["Incident Runbook (planned)"]
    TRACE["Distributed Tracing\nJaeger / Zipkin (expansion)"]
    ACT --> PROM
    PROM --> GRF
    OTEL --> TRACE
    SLO --> ALRT
  end

  %% ── CI/CD ────────────────────────────────────────────────────────────
  subgraph CICD["CI/CD — GitHub Actions"]
    COMP["Compile"]
    TSTS["Tests"]
    DTKT["detekt"]
    KLNT["ktlint"]
    KOVR["Kover Coverage"]
    SBOM["CycloneDX SBOM"]
    CBLD["Container Build\nmain branch"]
    REL["Release Packaging + Signing (planned)"]
    SBOM --> REL
    CBLD --> REL
  end

  %% ── Security ─────────────────────────────────────────────────────────
  subgraph SEC["Security and Compliance"]
    SSCAN["Secret Scanning (planned)"]
    DDEP["Dependency Lockfiles (planned)"]
    ISCAN["Container Image Scanning (planned)"]
    SLSA["SLSA Provenance (planned)"]
    AUTHZ["Authorization Layer + Policy Tests (planned)"]
    PIIG["PII Classification Guide (planned)"]
    THRT["Threat Model (planned)"]
    VAULT["HashiCorp Vault\nSecret Management (expansion)"]
    SAST["SAST Integration (expansion)"]
  end

  %% ── Platform Template ────────────────────────────────────────────────
  subgraph PLAT["Platform Template — Phase 6"]
    BL["build-logic\nGradle Convention Plugins (planned)"]
    CMOD["Common Modules\nerror · observability · idempotency (planned)"]
    BACK["Backstage Catalog Descriptor (planned)"]
    STPL["Reusable Service Template (planned)"]
    ONBRD["Onboarding Checklist (planned)"]
    GRULE["GitHub Repo Ruleset (planned)"]
    STPL --> BL
    STPL --> CMOD
  end

  %% ── Testing Strategy ─────────────────────────────────────────────────
  subgraph TSTG["Testing Strategy"]
    TU["Domain Unit Tests"]
    TA["Application Tests"]
    TTC["Testcontainers Integration Tests (planned)"]
    TAPI["API Validation Tests"]
    TCON["Contract Tests — Pact (planned)"]
    TDSL["Test Builders + Kotlin DSL Fixtures (planned)"]
  end

  %% ── External Systems ─────────────────────────────────────────────────
  subgraph EXT["External Systems"]
    KAFKA["Kafka / Message Broker (planned)"]
    FRAUD["Risk/Fraud Provider (planned)"]
    NOTIF["Notification Service\nemail · SMS (expansion)"]
    KYCA["KYC/AML Service (expansion)"]
    SETTLE["External Settlement / Acquirer (expansion)"]
    PDOUT["PagerDuty Alerting (expansion)"]
    APIGW["API Gateway / Rate Limiting (expansion)"]
    REDIS["Redis\nDistributed Idempotency Cache (expansion)"]
  end

  %% ── Cross-system connections ─────────────────────────────────────────

  %% Client → Backend
  KTOR -->|"HTTP"| HTTPA

  %% Backend → Persistence
  JDBCA --> PG
  OUTBOXA --> OTBL

  %% Backend → External
  RISKA -->|"coroutine HTTP"| FRAUD
  OUTBOXA -->|"events"| KAFKA
  KAFKA --> NOTIF
  KAFKA --> SETTLE

  %% API Contract
  OAS -->|"generates typed client (planned)"| COMMON
  OAS -->|"documents"| IDEM
  ASYNC -->|"documents"| EVT

  %% Infrastructure
  CBLD --> DOCK

  %% Observability
  ACT -->|"metrics"| PROM
  OTEL -->|"spans"| GRF
  ALRT --> PDOUT

  %% Expansion integrations
  APIGW -->|"routes to"| HTTPA
  REDIS -->|"idempotency store"| HTTPA
  VAULT -->|"runtime secrets"| BACKEND
  HTTPA -->|"user actions"| KYCA

  %% Testing
  TTC --> PG
  TCON --> PACT
```
