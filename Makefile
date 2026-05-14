.PHONY: build test check run client-run client-dist db-up db-down image sbom

build:
	./gradlew clean build --no-daemon

test:
	./gradlew test --no-daemon

check:
	./gradlew detekt ktlintCheck koverXmlReport cyclonedxBom --no-daemon

run:
	./gradlew bootRun --no-daemon

db-up:
	docker compose up -d postgres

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
	./gradlew :desktop-client:distZip --no-daemon
