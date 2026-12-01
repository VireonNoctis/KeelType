# Roadmap

- Status: Phase 1 implementation in progress; Phase 0 documentation baseline complete
- Last reviewed: 2026-12-01

A phase is complete only when source, tests, device evidence and release documentation support the claim.

## Phase 0 — Product and security contract

**Documentation baseline complete.**

- [x] Product identity and always-free policy.
- [x] Local-first typing and mandatory encryption.
- [x] Native Android, React design/companion and Kotlin relay boundaries.
- [x] Feature inventory and application navigation.
- [x] User onboarding and Android IME activation sequence.
- [x] Destination source map and file ownership.
- [x] Monochrome visual and motion direction.
- [x] Proposed device support and fallback policy.
- [ ] Select exact Android/web/server toolchains.
- [ ] Select reviewed cryptographic protocol and storage implementation.

## Phase 1 — Shared visual system and app shells

**Implementation delivered; final build verification remains open.**

- [x] Canonical monochrome colour, spacing, radius, typography and key geometry tokens.
- [x] Versioned motion and reduced-motion contract.
- [x] Python generator for web CSS and native Android resources.
- [x] React + TypeScript workbench with interactive QWERTY/QWERTZ/AZERTY previews.
- [x] Phone, tablet and foldable preview modes with RTL and reduced-motion controls.
- [x] Component gallery for keys, candidates, toolbar, focus and disabled states.
- [x] Motion lab and token inspection.
- [x] Native Android application module and settings shell.
- [x] API 26 minimum / API 37 compile and target configuration.
- [x] Repository validation checks generated token parity.
- [ ] Commit and verify npm lockfile and Gradle wrapper.
- [ ] Run React production build and Android debug build in CI.
- [ ] Run browser accessibility and native device smoke checks.
- [ ] Add relay only after the cryptographic protocol boundary is selected; intentionally deferred.

**Gate:** reproducible builds; web and native token output agree; no web runtime in the IME; responsive and accessibility smoke checks pass.

## Phase 2 — Native IME and setup

Register InputMethodService; implement lifecycle-safe editor adapter; open Android settings to enable the keyboard; open system picker to select it; verify actual OS state; build native QWERTY, symbols, shift, backspace, space and editor actions; test text/email/number/password fields on API 26 and current API target.

**Gate:** user can install, enable, select and type; sensitive fields fail closed.

## Phase 3 — Core text and language

Editor-aware layouts, Unicode-safe composition, local dictionary, candidates, spellcheck, conservative autocorrect, next-word prediction, correction undo, personal dictionary, encrypted preferences, language switching, initial RTL and non-Latin packs.

**Gate:** core typing offline and low latency across editor types.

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

## Phase 8 — Companion and release readiness

Public docs, device management and recovery UI; browser security and accessibility; physical device matrix across API levels/OEMs/form factors; languages, RTL, reproducible signed release, package size, latency, memory and battery reports.

**Gate:** verified supported-device matrix, security review, accessibility evidence and release metrics.
