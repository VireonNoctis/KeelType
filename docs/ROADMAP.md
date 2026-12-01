
# Roadmap

- Status: planning baseline
- Last reviewed: 2026-12-01

This roadmap describes the intended sequence. A phase is not complete because its documentation exists; completion requires implementation and evidence.

## Phase 0 — Product and architecture baseline

**Current stage.**

- [x] Establish product identity and free/no-advertising policy.
- [x] Define native Android, React companion and Kotlin relay boundaries.
- [x] Specify mandatory local encryption and mandatory E2EE for sync.
- [x] Catalogue keyboard, language, accessibility and privacy capabilities.
- [x] Define data-flow, sensitive-field and storage requirements.
- [x] Define acceptance and release gates.
- [ ] Select the exact Android SDK / Gradle / Kotlin versions at implementation start.
- [ ] Select a cryptographic protocol/library after security review.

## Phase 1 — Native foundation

- Create the Android Gradle project and reproducible local/Codespaces setup.
- Register a minimal InputMethodService correctly.
- Implement lifecycle-safe editor and InputConnection adapters.
- Build a stable keyboard surface with QWERTY, symbols, shift and action keys.
- Add layout tests, device tests and input-session diagnostics that contain no content.
- Establish baseline APK/AAB, memory, startup and latency measurements.

**Gate:** reliable basic text entry in representative editors, with no network or personal data persistence.

## Phase 2 — Core editing and language

- InputType-aware layouts and safe field policy.
- Unicode/grapheme-safe editing and composition.
- Local dictionaries, candidate bar, spell checking and conservative autocorrect.
- Personal dictionary and encrypted preferences.
- Multiple layouts and language switching.
- Correction undo and cursor controls.

**Gate:** core typing is offline, robust and field-policy tested.

## Phase 3 — Full input surface

- Swipe typing and configurable gestures.
- Emoji and symbol search, recents and favourites.
- Clipboard surface with explicit access and sensitive-item exclusion.
- Snippets and shortcuts.
- Tablet, foldable, one-handed, split and floating layouts.
- Voice input with explicit on-device availability.
- Stylus handwriting capabilities and local recognition.
- Themes, haptics, sound and deeper customisation.

**Gate:** optional features degrade independently and do not inflate base storage unnecessarily.

## Phase 4 — Privacy and local security hardening

- Encrypted local store and key lifecycle.
- Sensitive-field and incognito enforcement.
- Data clearing, import/export and recovery behaviour.
- Permission review, log review and network capture.
- Fuzzing of dictionary, pack and persistence boundaries.
- Independent security review of local storage and data handling.

**Gate:** no plaintext personal persistence, no typed content telemetry and no fail-open storage path.

## Phase 5 — Kotlin relay and end-to-end sync

- Select an audited protocol and implementation.
- Implement pairing, identity verification and device management.
- Implement ciphertext-only envelope storage and delivery.
- Add replay protection, versioning, conflict resolution and bounded retention.
- Implement revocation, key rotation and user-controlled recovery.
- Add relay abuse controls and operational privacy documentation.

**Gate:** independent cryptographic review and end-to-end tests pass before public E2EE claims.

## Phase 6 — React companion

- Build the separate responsive React + TypeScript web application.
- Public documentation and release notes.
- Device pairing and device list.
- Sync state, conflicts, revocation and recovery guidance.
- Accessible loading, offline, error and empty states.
- Ensure no typed data reaches the companion.

**Gate:** browser bundle is separate from the keyboard and only handles management metadata and ciphertext transport.

## Phase 7 — Release readiness

- Supported Android version/device matrix.
- Accessibility, localisation and RTL verification.
- Reproducible signed releases and update process.
- APK/AAB and language-pack size measurements.
- Battery, memory and input latency benchmarks.
- Privacy and security audit.
- Public vulnerability reporting and support process.
- Licence, attribution and language-pack provenance review.
- Release notes and user-facing privacy documentation.

**Gate:** all product, security, accessibility and performance acceptance criteria have evidence.

## Release discipline

- No implementation phase is marked complete without a runnable artifact and tests.
- Scope reductions require an explicit decision; never remove a privacy or security guarantee merely to meet a date.
- Optional features must not compromise the core typing experience.
- No paid or advertising features may be introduced in any phase.
