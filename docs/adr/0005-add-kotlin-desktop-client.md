# 0005 — Add a Kotlin desktop client app

## Status

Accepted

## Context

The backend starter demonstrates Kotlin/JVM backend development, but a product-facing fintech system also needs a client that exercises the API contract from outside the service process.

The first client should be easy to run locally without Android Studio, emulator setup, generated code, or additional UI framework compatibility issues.

## Decision

Add `composeApp/desktop-client` as a Kotlin/JVM desktop client using Swing and the JDK HTTP client.

The app calls:

- `GET /actuator/health`
- `POST /payments`
- `GET /payments/{id}`

It sends the required `Idempotency-Key` header for payment creation.

## Consequences

Positive:

- The entire repository remains Kotlin-first.
- The client can be run on any JDK 21 development machine.
- The backend API can be exercised manually without curl/Postman.
- The package structure leaves room for Compose Multiplatform or Android later.

Negative:

- Swing is not the final product UI direction.
- Manual JSON parsing is acceptable for the starter but not production-grade.
- The app currently lacks authentication and generated API contract checks.

## Follow-up

Move to a generated OpenAPI client, Ktor Client, or shared API module once the backend API stabilizes.
