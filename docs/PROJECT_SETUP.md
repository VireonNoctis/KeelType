# Project setup and implementation checklist

The repository contains the Phase 1 design system and workbench plus the first Phase 2 native direct-input IME slice. Repository CI, including Android JVM tests and debug APK assembly on API 36, has passed; physical-device verification remains pending. The destination tree is in [Project map](PROJECT_MAP.md). Continue adding only source-backed folders; do not create empty architecture shells.

## Product baseline

- [x] Always-free/no-ads/no-premium policy.
- [x] Native Android IME, React visual workbench/companion and Kotlin relay boundaries.
- [x] Comprehensive feature inventory and app navigation.
- [x] User onboarding and Android keyboard activation flow.
- [x] Target source map and file ownership.
- [x] Monochrome visual language and motion rules.
- [x] Proposed device support/capability fallback policy.
- [ ] Select software licence and security reporting route.
- [ ] Publish verified physical-device support matrix.

## Android foundation

- [x] Select Android Gradle Plugin 9.5.0, Gradle 9.9.1, built-in Kotlin and JDK 17; API 37 remains the app default and API 36 is the verified CI build baseline.
- [x] Create one application module and application ID/namespace (dev.keeltype.app).
- [x] Configure minSdk 26 and targetSdk 37 (API 36 is the current verified CI compile baseline).
- [x] Register the native InputMethodService with the required binding permission and XML metadata.
- [x] Implement the Android keyboard-settings handoff, system picker and enabled/selected-state checks.
- [x] Implement lifecycle-scoped editor input and direct InputConnection commits, with raw-key fallback for TYPE_NULL.
- [x] Add conservative editor field policy and no-personalised-learning handling.
- [x] Build native QWERTY/symbol, shift, backspace, space, numeric/phone and editor-action keys.
- [x] Add JVM field-policy tests and pass them in CI.
- [x] Pass Android unit tests and debug assembly in CI on API 36.
- [x] Publish the API 36 debug APK as a seven-day CI artifact with size and SHA-256 reporting.
- [ ] Smoke-test install, enable, selection and editor input on physical devices.
- [ ] Add measured APK/AAB size reporting from release artefacts.

## Visual system and web workbench

- [x] Add shared token data under design/tokens/.
- [x] Add motion and reduced-motion data under design/motion/.
- [x] Build React + TypeScript workbench in web/ with Tailwind CSS v4.
- [x] Add keyboard and component-state gallery.
- [x] Add interactive layout prototypes and phone/tablet/foldable previews.
- [x] Add motion, RTL and reduced-motion previews, including OS reduced-motion support for Three.js.
- [x] Generate Android resources and the Tailwind theme from the same source.
- [x] Keep all preview input synthetic and isolated.
- [x] Commit npm lockfile and Gradle wrapper; run typecheck, token tests, React production build and Android debug assembly in CI.
- [ ] Add automated browser accessibility tests and a visual regression baseline.

## Language assets

- [ ] Define versioned language-pack manifest.
- [ ] Review pack sources, licences and attribution.
- [ ] Define compressed/installed size limits.
- [ ] Build first offline dictionary without remote inference.
- [ ] Add pack signature/hash validation and atomic installation.
- [ ] Test Unicode, grapheme, RTL and code-switching.
- [ ] Gate models by memory, locale, storage and measured latency.

## Privacy and security

- [ ] Choose encrypted local storage after schema review.
- [ ] Design Keystore-backed key lifecycle.
- [ ] Implement authenticated encryption with unique nonces and schema binding.
- [ ] Test corruption, backup, restore, key invalidation and deletion.
- [ ] Test sensitive and unknown editor fields fail closed.
- [ ] Verify logs/crash reports/diagnostics do not include typed content.
- [ ] Review clipboard, voice, camera, media and search boundaries.
- [ ] Obtain independent review of security-sensitive implementation.

## Full keyboard capabilities

- [ ] Add swipe input and editing gestures.
- [ ] Add emoji/symbols, stickers and explicit GIF search.
- [ ] Add clipboard, smart extraction, pinning and bounded encrypted history.
- [ ] Add snippets and personal dictionary.
- [ ] Add multilingual layouts, detection and code-switching.
- [ ] Add one-handed, floating, split, tablet and foldable layouts.
- [ ] Add explicit on-device voice input.
- [ ] Add handwriting and stylus support.
- [ ] Add local translation and writing tools.
- [ ] Add Morse and other supported accessible input modes.

## Relay and sync

- [ ] Choose maintained, independently reviewed crypto protocol/library.
- [ ] Specify pairing, identity, revocation and key rotation.
- [ ] Implement ciphertext-only envelopes and bounded metadata.
- [ ] Add replay, ordering, conflict and expiry handling.
- [ ] Implement recovery and lost-device tests.
- [ ] Complete independent crypto review before public E2EE claims.

## Web companion

- [ ] Add public product/setup/accessibility/privacy/release pages.
- [ ] Add device pairing and identity verification.
- [ ] Add device list, safe labels, sync status and revocation.
- [ ] Add recovery guidance and manual QR fallback.
- [ ] Keep plaintext typed content and decrypted personal data out of web state.
- [ ] Add 404, metadata, browser tests and accessibility checks.

## Device and release gates

- [ ] Add Gradle jobs after android/ exists.
- [ ] Add web lint/typecheck/test/build after web/ exists.
- [ ] Add relay tests after server/ exists.
- [ ] Add token and pack validation.
- [ ] Configure dependency review, secret scanning and push protection.
- [ ] Produce signed reproducible releases.
- [ ] Test API 26–37, multiple OEMs, phones, tablets, foldables and low-memory devices.
- [ ] Test RTL, TalkBack, Switch Access, font scaling and reduced motion.
- [ ] Report actual APK/AAB, pack size, latency, memory and battery.

## Before completing Phase 2

The first native direct-input slice is now in source. Verify the Android unit-test and debug-build jobs, install it on API 26 and a current device, exercise enable/select/typing and sensitive-field behaviour, then record physical accessibility and performance evidence. Do not begin personal-data persistence until the encrypted-storage implementation has been selected and reviewed.
