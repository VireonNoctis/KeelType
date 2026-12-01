
# Security policy

KeelType handles text input across Android applications. Treat every issue involving editor context, local persistence, synchronisation, keys, clipboard, voice input or relay behaviour as security-sensitive.

## Reporting a vulnerability

Do not disclose suspected vulnerabilities in public issues, discussions, pull requests or chat.

Use GitHub's **Report a vulnerability** feature in the repository Security tab when private vulnerability reporting is enabled. If it is unavailable, contact the maintainers through a privately published route and ask for a secure reporting channel. Do not publish exploit details while arranging contact.

Do not include real text typed into other apps, passwords, access tokens, clipboard data, recovery codes, private keys, personal data or screenshots containing sensitive information. Use synthetic reproduction data.

## Scope

Reports may concern:

- Android IME service, editor integration and field classification.
- Sensitive-field detection and learning isolation.
- Encrypted local storage, key access, backup and recovery.
- Device pairing, synchronisation, relay envelopes, replay protection, revocation and key rotation.
- Companion device-management interfaces.
- Language-pack distribution, validation and update integrity.
- Dependency, build, release and signing pipelines.
- Information leakage through logs, diagnostics, crash reports or network metadata.

## Product security boundaries

KeelType cannot protect text after it is committed into the destination application, protect a compromised operating system or device, or prevent the destination application from transmitting its own content. Android may expose limited editor context to an IME as part of the platform contract.

These limitations do not permit KeelType to collect or forward typed content to its own infrastructure.

## What to include

A useful private report includes the affected version or commit, platform and device class, impact, a minimal reproduction using synthetic content, and any relevant sanitized logs. Do not attach user text or secrets.

## Response and disclosure

Maintainers will triage and investigate reports, communicate expected remediation where possible and coordinate disclosure with the reporter. No response-time or fix-time guarantee is implied until a supported security process is staffed.

Before a public application release, enable private vulnerability reporting, document supported versions and publish a monitored security contact route.
