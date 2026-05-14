# Kotlin Desktop Client App

This repository includes a small Kotlin/JVM desktop app in `apps/desktop-client` that interfaces with the backend payment API.

The client deliberately starts as a low-dependency Kotlin desktop app:

- Kotlin/JVM
- Java Swing UI from Kotlin
- JDK `HttpClient`
- no generated client code yet
- no Android Studio requirement

This makes the app easy to run while the backend and API contract are still evolving. The roadmap below explains when to upgrade this into Compose Multiplatform, Android, or a generated SDK.

## Run the backend

```bash
make db-up
make run
```

Or run the full local stack:

```bash
docker compose up --build
```

## Run the desktop app

```bash
make client-run
```

Or directly:

```bash
./gradlew :desktop-client:run --no-daemon
```

## What the client can do

The app currently supports:

1. Checking backend health via `GET /actuator/health`.
2. Creating a payment via `POST /payments`.
3. Sending the required `Idempotency-Key` header.
4. Displaying idempotent replay responses.
5. Fetching an existing payment via `GET /payments/{id}`.
6. Validating UUIDs, amount, and ISO currency code before sending requests.
7. Rendering structured backend validation errors when the API returns `ErrorResponse`.

## Manual flow

1. Start PostgreSQL and the backend.
2. Run the client app.
3. Click **Check backend health**.
4. Click **Create payment**.
5. Copy or keep the returned payment ID.
6. Click **Fetch payment**.
7. Click **Create payment** again with the same idempotency key to verify replay behavior.
8. Click **New idempotency key** before creating a genuinely new payment.

## Client architecture

```text
apps/desktop-client/src/main/kotlin/com/ryangr0/fintechstarter/client
  Main.kt
  api/
    Models.kt
    PaymentsApiClient.kt
  ui/
    FintechClientFrame.kt
```

The split is intentional:

- `api` contains backend-facing request/response models and HTTP calls.
- `ui` contains desktop-specific Swing code.
- future Android, Compose, or web clients should reuse the API concepts but not necessarily the Swing UI.

## Current limitations

The MVP client uses a tiny schema-specific JSON encoder/parser to avoid introducing extra dependencies before the API is stable. That is acceptable for this starter, but not for a production app.

Production upgrades:

- generate a client from `docs/api/openapi.yaml`, or
- use Ktor Client plus `kotlinx.serialization`, or
- use Jackson/Moshi with a shared API model module.

## Roadmap

### Phase 1 — MVP desktop client

- [x] Kotlin desktop app
- [x] Health check
- [x] Create payment
- [x] Fetch payment
- [x] Idempotency-key handling
- [x] Basic response log

### Phase 2 — API client quality

- [ ] Replace manual JSON with generated OpenAPI client or Ktor Client + serialization.
- [x] Add client-side validation for UUID, amount, and ISO currency code.
- [x] Add typed error model matching backend `ErrorResponse`.
- [ ] Add retry policy only for safe/idempotent operations.
- [ ] Add correlation ID header and display it in the UI.

### Phase 3 — Real app UX

- [ ] Payment list/search screen.
- [ ] Payment details screen.
- [ ] Environment selector: local, staging, production.
- [ ] Authentication placeholder.
- [ ] Audit/event timeline display.
- [ ] Reconciliation/admin views.

### Phase 4 — Compose Multiplatform or Android

- [ ] Move API client into a shared Kotlin module.
- [ ] Build a Compose Multiplatform desktop UI.
- [ ] Add Android target if the product direction needs mobile.
- [ ] Add secure token storage per platform.
- [ ] Add release packaging/signing.
