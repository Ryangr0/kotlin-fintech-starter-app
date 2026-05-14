# Security Baseline

## Required controls

- Dependency update automation
- SBOM generation
- Secret scanning
- Container image scanning
- Least-privilege deployment credentials
- No secrets in repository
- TLS on all external traffic
- Audit logging for sensitive operations

## Kotlin/JVM-specific notes

- Do not deserialize untrusted polymorphic types casually.
- Validate all external input.
- Treat Java platform types as nullable unless proven otherwise.
- Keep Jackson configuration strict and reviewed.
- Avoid reflection-heavy magic in critical paths unless necessary.

## Sensitive data

Do not log:

- passwords
- tokens
- API keys
- full bank account numbers
- full card numbers
- raw KYC documents
- personal identifiers unless explicitly approved

## Future work

- Threat model
- Security test suite
- SAST integration
- Dependency lockfiles
- Artifact signing
- Image signing
- Runtime policy enforcement
