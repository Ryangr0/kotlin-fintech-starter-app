ANDROID_HOME ?= $(HOME)/Android/Sdk
ANDROID_SDK_ROOT ?= $(ANDROID_HOME)
ANDROID_TOOLS_PATH := $(ANDROID_HOME)/platform-tools:$(ANDROID_HOME)/emulator:$(ANDROID_HOME)/cmdline-tools/latest/bin:$(PATH)

export ANDROID_HOME
export ANDROID_SDK_ROOT
export PATH := $(ANDROID_TOOLS_PATH)

.PHONY: build test check run client-run client-dist client-android-assemble client-android-install client-android-install-device client-android-install-emulator client-android-emulator client-android-avds client-android-devices client-android-reverse client-android-unreverse client-android-doctor db-up db-down image sbom

APP_PORT ?= 8080
ANDROID_CLIENT_APK=apps/desktop-client/build/outputs/apk/debug/desktop-client-debug.apk

build:
	./gradlew clean :build --no-daemon

test:
	./gradlew :test --no-daemon

check:
	./gradlew detekt ktlintCheck koverXmlReport cyclonedxBom --no-daemon

run:
	@$(MAKE) --no-print-directory db-up
	@if curl -fsS "http://localhost:$(APP_PORT)/actuator/health" >/dev/null 2>&1; then \
		echo "Backend already running at http://localhost:$(APP_PORT)"; \
	elif command -v lsof >/dev/null 2>&1 && lsof -nP -iTCP:$(APP_PORT) -sTCP:LISTEN >/dev/null 2>&1; then \
		echo "Port $(APP_PORT) is already in use by another process."; \
		lsof -nP -iTCP:$(APP_PORT) -sTCP:LISTEN; \
		exit 1; \
	else \
		./gradlew -PincludeDesktopClient=false bootRun --no-daemon --args='--server.port=$(APP_PORT)'; \
	fi

db-up:
	docker compose up -d --wait postgres

db-down:
	docker compose down

image:
	./gradlew bootJar --no-daemon
	docker build -t kotlin-fintech-starter:local .

sbom:
	./gradlew cyclonedxBom --no-daemon

client-run:
	./gradlew :desktop-client:run --no-daemon

client-dist:
	./gradlew :desktop-client:packageDistributionForCurrentOS --no-daemon

client-android-assemble:
	./gradlew :desktop-client:assembleDebug --no-daemon

client-android-install:
	./gradlew :desktop-client:installDebug --no-daemon

client-android-install-device: client-android-assemble
	adb -d install -r $(ANDROID_CLIENT_APK)

client-android-install-emulator: client-android-assemble
	adb -e install -r $(ANDROID_CLIENT_APK)

client-android-emulator:
	emulator -avd fintech-api36

client-android-avds:
	emulator -list-avds

client-android-devices:
	adb devices -l

client-android-reverse:
	adb reverse tcp:8080 tcp:8080

client-android-unreverse:
	adb reverse --remove tcp:8080

client-android-doctor:
	@printf 'ANDROID_HOME=%s\n' "$$ANDROID_HOME"
	@printf 'ANDROID_SDK_ROOT=%s\n' "$$ANDROID_SDK_ROOT"
	@if [ -f local.properties ]; then grep '^sdk.dir=' local.properties; else echo 'local.properties missing'; fi
	@command -v sdkmanager >/dev/null 2>&1 && sdkmanager --version || echo 'sdkmanager not found in PATH'
	@command -v emulator >/dev/null 2>&1 && emulator -list-avds || echo 'emulator not found in PATH'
	@command -v adb >/dev/null 2>&1 && adb devices -l || echo 'adb not found in PATH'
