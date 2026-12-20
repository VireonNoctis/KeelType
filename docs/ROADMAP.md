# Roadmap

- Status: Phase 0 documentation baseline complete; Phase 1 delivered; initial Phase 2 native IME slice implemented and CI-verified, physical-device verification pending
- Last reviewed: 2026-12-20

A phase is complete only when its source, tests, build evidence and documentation agree. Planned, implemented, built, device-tested and released are separate states.

## Phase 0 — Product and security contract

**Documentation baseline complete.**

- [x] Product identity and always-free policy.
- [x] Local-first typing and mandatory encryption policy.
- [x] Native Android, React workbench/companion and Kotlin relay boundaries.
- [x] Feature inventory, application navigation and onboarding sequence.
- [x] Destination source map and ownership rules.
- [x] Monochrome visual and motion direction.
- [x] Proposed device support and capability fallback policy.
- [ ] Select the reviewed cryptographic protocol and encrypted storage implementation before sync/storage implementation.

## Phase 1 — Shared visual system and app shells

**Implemented; CI build evidence exists. Repository reproducibility outputs are being committed by the main-branch CI job.**

- [x] Canonical monochrome colour, spacing, radius, typography and key geometry tokens.
- [x] Versioned motion and reduced-motion contract.
- [x] Generator for Tailwind theme CSS and native Android resources.
- [x] React + TypeScript workbench with Tailwind CSS v4 as its only styling system.
- [x] Lazy Three.js keycap study isolated to the web workbench; it pauses offscreen, when hidden and under reduced motion, and has a static fallback.
- [x] Interactive QWERTY, QWERTZ and AZERTY keyboard previews with synthetic text.
- [x] Phone, tablet and foldable form-factor previews plus RTL and reduced-motion controls.
- [x] Component gallery, focus/disabled states, motion lab and token inspection.
- [x] Native Android application module and settings shell.
- [x] Application ID and minSdk 26; API 37 remains the configured compile/target default.
- [x] CI validation, token tests, npm lock generation, npm ci, typecheck, React production build and Android debug assembly against API 36.
- [ ] Complete browser accessibility review and visual regression baseline.
- [ ] Complete physical-device smoke checks for the native settings shell.
- [ ] Verify a stable API 37 Android SDK package in CI and build against it.
- [ ] Verify the repository contains the generated npm lockfile and Gradle wrapper files after the main-branch commit job.

The Kotlin relay is intentionally not created in Phase 1. Its protocol, identity, revocation and key lifecycle must be selected and reviewed before a server skeleton would be meaningful.

**Gate:** reproducible npm and Gradle entry points are committed; token outputs match; web build and Android debug build pass; Tailwind is the only web styling system; Three.js remains isolated from Android; accessibility and device smoke-check evidence is recorded.

## Phase 2 — Native IME and setup

**Initial direct-input slice implemented in source; CI and physical-device verification pending.**

- [x] Register a native InputMethodService with the platform binding permission and method metadata.
- [x] Add system keyboard-settings handoff and verify enabled/selected state from Android.
- [x] Add the system input-method picker without attempting to change protected system settings.
- [x] Implement editor-aware native tap input through the active InputConnection, including raw-key fallback for editors that declare TYPE_NULL.
- [x] Implement QWERTY and symbols, shift, space, backspace and editor actions.
- [x] Add number, date/time and phone layouts plus email and URI key variants.
- [x] Classify password and unknown fields conservatively; avoid surrounding-text reads in those fields.
- [x] Add JVM field-policy tests for password variants, the no-personalised-learning flag and specialised/unknown editor types.
- [x] Pass the repository CI contract, Android unit-test and debug-assembly jobs on the implementation commit ([CI run](https://github.com/VireonNoctis/KeelType/actions/runs/50635745101)).
- [x] Publish the API 36 debug APK as a short-lived CI artifact with size and SHA-256 reporting for device verification.
- [ ] Smoke-test enable, selection and typing on API 26 and a current Android device, including text, email, numeric and password editors.
- [ ] Verify TalkBack labels, display scaling, key touch targets and lifecycle changes on physical devices.

**Gate:** CI passed on API 36, but Phase 2 is not complete until physical-device checks pass and sensitive-field behaviour is confirmed on-device. This first slice is tap-only: language intelligence, personal storage and optional input modes remain later work.

## Phase 3 — Core text and language

Editor-aware layouts, Unicode-safe composition, local dictionary, candidates, spellcheck, conservative autocorrect, next-word prediction, correction undo, personal dictionary, encrypted preferences, language switching, initial RTL and non-Latin packs.

**Gate:** core typing works offline with low latency across editor types.

## Phase 4 — Full keyboard surface

Glide typing, cursor/selection tools, emoji and symbols, sticker/GIF panels, clipboard smart extraction and pinning, snippets, one-handed/floating/split/tablet/foldable layouts, toolbar customisation, theme and haptics.

**Gate:** optional features degrade independently and do not block typing.

## Phase 5 — Advanced local intelligence and accessibility

On-device voice, punctuation and correction; handwriting/stylus; local translation and writing tools; Morse and alternate input; TalkBack, Switch Access, contrast, reduced motion and font scaling.

**Gate:** feature availability matrix is published; no cloud inference or unnecessary permissions.

## Phase 6 — Local encryption and privacy hardening

Encrypted store and key lifecycle, sensitive/incognito enforcement, retention, clear/export/recovery, permission review, log/network review, fuzzing and independent security review.

**Gate:** no plaintext personal persistence, typing telemetry or fail-open storage.

## Phase 7 — Relay and end-to-end sync

Reviewed protocol, pairing and identity, ciphertext-only delivery, replay/version/conflict rules, retention, revocation, key rotation, recovery and relay abuse protection.

**Gate:** independent cryptographic review and end-to-end tests before public E2EE claims.

## Phase 8 — Web companion and device management

Public docs and policy pages; authenticated device pairing and identity verification; device list, labels, sync status, revocation and recovery guidance; browser security and accessibility.

**Gate:** companion cannot access typed content, decrypted dictionaries or plaintext keys; pairing and revocation tests pass.

## Phase 9 — Compatibility, optimisation and release

Physical device matrix across API levels, OEMs and form factors; language and RTL coverage; TalkBack/Switch Access/font scaling; reproducible signed release; package size, latency, memory, battery and network reports.

**Gate:** verified supported-device matrix, security and accessibility evidence, release metrics and operational recovery procedures.
