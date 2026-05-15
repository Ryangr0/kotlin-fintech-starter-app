# Compose Multiplatform Client App

This repository includes a shared Compose Multiplatform client in `composeApp/desktop-client` that targets both desktop and Android while talking to the backend payment API.

The current client stack is intentionally modern and shared-first:

- Kotlin Multiplatform
- Compose Multiplatform for shared UI
- Material 3 UI on both desktop and Android
- Ktor Client with `kotlinx.serialization`
- common ViewModel state and validation logic

This keeps one payment workbench codebase for both platforms while still allowing platform-specific defaults such as backend host selection.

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
./gradlew :desktop-client:desktopRun --no-daemon
```

## Build the Android app

```bash
make client-android-assemble
```

Or directly:

```bash
./gradlew :desktop-client:assembleDebug --no-daemon
```

## Android development setup

Use Android Studio to install the Android SDK, platform tools, emulator, and at least one recent system image. For this project, the simplest local setup is:

1. Install Android Studio.
2. Install an SDK platform matching the project's compile SDK.
3. Create `local.properties` at the repository root with your SDK path, for example:

```properties
sdk.dir=/home/your-user/Android/Sdk
```

4. Optionally export `ANDROID_HOME` in your shell profile so `adb` and emulator tools are easy to run from the terminal.
5. Verify the local environment with:

```bash
make client-android-doctor
```

The current Android guidance still recognizes `ANDROID_HOME` for SDK discovery, while `ANDROID_SDK_ROOT` is deprecated and must stay consistent if you still set it.

## Install on an emulator

1. Start the backend with `make db-up` and `make run`.
2. Launch an Android emulator from Android Studio.
3. Install the app with `make client-android-install-emulator`.
4. Keep the default app base URL at `http://10.0.2.2:8080`, or tap the emulator preset in the UI.

That address is the emulator bridge back to the host machine, so it is the correct default for local backend testing from the emulator.

## Install on a physical phone

1. Enable Developer options and USB debugging on the phone.
2. Connect the phone over USB and accept the debugging RSA prompt.
3. Confirm the device is visible with `make client-android-devices`.
4. Start the backend with `make db-up` and `make run`.
5. Run `make client-android-reverse`.
6. Install the app with `make client-android-install-device`.
7. In the app, tap the USB reverse preset so the base URL is `http://localhost:8080`.

If only one Android target is connected, `make client-android-install` is fine. When both a phone and emulator are attached, use the explicit emulator or device install target so `adb` does not report an ambiguous target.

`adb reverse tcp:8080 tcp:8080` makes the phone's localhost port 8080 talk to the backend running on your development machine, which is the cleanest phone-testing path during local development.

## Test on a phone over Wi-Fi

If you do not want to stay on USB:

1. Pair the phone with `adb` over Wi-Fi from Android Studio or with the `adb pair` and `adb connect` flow.
2. Make sure the phone and workstation are on the same network.
3. Either keep using `adb reverse` if the device remains connected that way, or set the app base URL to your workstation's LAN IP, such as `http://192.168.1.10:8080`.
4. The app includes a LAN URL template button; replace the sample IP with the real one for your machine.

## What the client can do

The shared app currently supports:

1. Checking backend health via `GET /actuator/health`.
2. Creating a payment via `POST /payments`.
3. Sending the required `Idempotency-Key` header.
4. Displaying idempotent replay responses.
5. Fetching an existing payment via `GET /payments/{id}`.
6. Validating UUIDs, amount, and ISO currency code before sending requests.
7. Rendering structured backend validation errors when the API returns `ErrorResponse`.

Platform defaults:

- Desktop uses `http://localhost:8080`.
- Android uses `http://10.0.2.2:8080` for the emulator loopback bridge.
- Both targets allow editing the backend base URL in the UI.
- Android also includes presets for emulator, USB reverse localhost, and a LAN URL template.

## Manual flow

1. Start PostgreSQL and the backend.
2. Run the desktop app or install the Android debug APK.
3. Click **Check backend health**.
4. Click **Create payment**.
5. Copy or keep the returned payment ID.
6. Click **Fetch payment**.
7. Click **Create payment** again with the same idempotency key to verify replay behavior.
8. Click **New idempotency key** before creating a genuinely new payment.

## Client architecture

```text
composeApp/desktop-client/src/commonMain/kotlin/com/ryangr0/fintechstarter/client
  api/
    Models.kt
    PaymentsApiClient.kt
  platform/
    PlatformDefaults.kt
  ui/
    App.kt
    ClientAppViewModel.kt
composeApp/desktop-client/src/desktopMain/kotlin/com/ryangr0/fintechstarter/client
  Main.kt
composeApp/desktop-client/src/androidMain/kotlin/com/ryangr0/fintechstarter/client
  MainActivity.kt
```

The split is intentional:

- `commonMain` contains the shared Compose UI, validation, and HTTP client.
- `desktopMain` provides the desktop launcher and desktop defaults.
- `androidMain` provides the Android activity, manifest, and emulator-friendly defaults.

## Current limitations

The client now uses a shared Compose and Ktor stack, but it is still intentionally a workbench rather than a product app.

Remaining upgrades:

- generate a client from `docs/api/openapi.yaml`, or
- add authenticated environments and secure token storage, or
- split reusable API/domain contracts into a dedicated shared module if the client surface grows.

## Roadmap

### Phase 1 — MVP desktop client

- [x] Kotlin desktop app
- [x] Health check
- [x] Create payment
- [x] Fetch payment
- [x] Idempotency-key handling
- [x] Basic response log

### Phase 2 — API client quality

- [x] Replace manual JSON with Ktor Client + serialization.
- [x] Add client-side validation for UUID, amount, and ISO currency code.
- [x] Add typed error model matching backend `ErrorResponse`.
- [x] Share request/response models through a dedicated multiplatform client layer.
- [x] Add client tests around idempotency replay and error rendering.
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

- [x] Move API client into a shared Kotlin module.
- [x] Build a Compose Multiplatform desktop UI.
- [x] Add Android target if the product direction needs mobile.
- [ ] Add secure token storage per platform.
- [ ] Add release packaging/signing.
