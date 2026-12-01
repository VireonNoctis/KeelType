# Project setup and implementation checklist

The repository now contains the Phase 1 design source, React workbench and native Android settings shell. The destination tree is in [Project map](PROJECT_MAP.md). Continue adding only source-backed folders; do not create empty architecture shells.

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
- [x] Create one application module and application ID/namespace (`dev.keeltype.app`).
- [ ] Register InputMethodService and native settings/onboarding activity.
- [x] Configure minSdk 26 and targetSdk 37 (API 36 is the current verified CI compile baseline).
- [ ] Implement system settings handoff for enabling the IME.
- [ ] Implement system input-method picker and verify active method on return.
- [ ] Implement editor/InputConnection adapter, field policy and lifecycle handling.
- [ ] Build native QWERTY, symbols, shift, backspace, space and action keys.
- [ ] Add JVM, instrumented and IME tests.
- [ ] Add baseline size reporting and real build commands to docs.

## Visual system and web workbench

- [x] Add shared token data under design/tokens/.
- [x] Add motion and reduced-motion data under design/motion/.
- [x] Build React + TypeScript workbench in web/ with Tailwind CSS v4.
- [x] Add keyboard and component-state gallery.
- [x] Add interactive layout prototypes and phone/tablet/foldable previews.
- [x] Add motion, RTL and reduced-motion previews, including OS reduced-motion support for Three.js.
- [ ] Add contrast, focus, target-size and screen-reader review.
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

## Before the first implementation commit

Phase 1 foundations are committed. Before Phase 2, re-read AGENTS.md and product/security contracts; verify current Android input-method documentation; then implement one runnable native input-method slice with tests and update architecture/setup/roadmap to match actual code.
