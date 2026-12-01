# Architecture

- Status: target architecture; implementation not started
- Last reviewed: 2026-12-01

## System overview

KeelType separates the latency-critical Android input path from optional management and synchronisation services.

![KeelType system architecture](../assets/keeltype-architecture.svg)

The native Android app owns everything that must happen while the user is typing. The React companion and Kotlin relay are independent runtimes. Neither participates in character delivery to the focused editor.

## Runtime boundaries

| Boundary | Technology | Owns | Must not own |
| --- | --- | --- | --- |
| Android app | Kotlin + Android SDK | IME lifecycle, keyboard UI, editor adapter, local language engine, encrypted local store, settings | Web runtime, server-side inference, typing analytics |
| Language assets | Versioned compressed data packs | Dictionaries, locale metadata, optional model data | User text or runtime network requests |
| Companion | React + TypeScript | Documentation, pairing UI, device management and recovery guidance | Keystroke input, decrypted typing history or local keyboard rendering |
| Relay | Kotlin server | Pairing coordination, ciphertext envelopes, delivery metadata, abuse controls | Decryption keys, plaintext dictionaries, typed content or suggestions |
| Build and release tooling | Gradle, Node package tooling and CI | Reproducible builds, pack validation, tests and release artifacts | Production secrets or user content |

## Android application modules

The first implementation should begin as a deliberately small Gradle project. Do not split it into many Gradle modules until build times, dependency isolation or ownership demonstrate a benefit.

| Area | Responsibility |
| --- | --- |
| IME service | Implements the Android InputMethodService lifecycle and activates the keyboard for the current editor. |
| Keyboard presentation | Renders keys, candidates, toolbar and alternate layouts using native Android views and drawing. |
| Editor adapter | Wraps InputConnection operations, editor metadata and lifecycle-safe text composition. |
| Input controller | Converts touch, gesture, stylus and hardware events into explicit input actions. |
| Field policy | Classifies text, password, numeric, URL, email, search and sensitive fields before language features run. |
| Language engine | Provides local segmentation, dictionaries, scoring, autocorrect, next-word prediction and swipe decoding. |
| Local data | Owns encrypted user dictionary, preferences, snippets, eligible learning signals and bounded caches. |
| Security boundary | Owns key access, authenticated encryption, data clearing, incognito policy and sync payload preparation. |
| Settings | Owns onboarding, language packs, keyboard configuration, privacy controls and accessibility settings. |

Feature-specific code should remain near its owning capability. Platform and persistence interfaces should be narrow. The editor adapter must not know how dictionaries are stored, and the language engine must not call Android UI APIs.

## Input and data flow

1. Android starts an IME session and provides EditorInfo.
2. The IME classifies the field and selects a safe keyboard mode.
3. Local input handling translates key, swipe, voice or handwriting events into candidate text.
4. The local language engine receives only the bounded context allowed by the field policy.
5. KeelType updates the composing region or commits selected text through InputConnection.
6. Eligible learning signals are written to the encrypted local store. Raw sentences are not persisted.
7. Synchronisation, when enabled, packages supported personal data and encrypts it on-device before relay transport.

See [Input pipeline](INPUT_PIPELINE.md) and [Security model](SECURITY_MODEL.md).

## Synchronisation flow

![KeelType encrypted synchronisation](../assets/keeltype-encrypted-sync.svg)

- The client creates and owns synchronisation secrets.
- Device pairing transfers key material through an authenticated end-to-end exchange.
- The relay accepts opaque encrypted envelopes over TLS.
- Receiving devices validate and decrypt locally.
- Revocation prevents future delivery and triggers key rotation.
- The server may observe network and delivery metadata such as IP address, envelope size and request time. These limits must be documented and minimised.

## Target repository layout

This is a destination map, not a set of empty folders to create now.

```text
android/                 Native Android keyboard and settings
  app/                   Android application and IME entry points
  build-logic/           Only if shared Gradle build logic becomes necessary
web/                     React + TypeScript companion
server/                  Kotlin relay service
language-packs/          Pack manifests, source licences and build tooling
assets/                  Brand and accessible documentation diagrams
docs/                    Product, architecture, security and operations docs
scripts/                 Dependency-light validation and release tooling
```

Do not create a directory until a real file belongs to it. Do not introduce a shared Kotlin multiplatform runtime merely to share a few data structures across the Android app and server.

## Dependency direction

- Platform adapters depend on domain interfaces.
- Domain logic depends on Kotlin and stable local interfaces, not on Android views, React or server frameworks.
- The Android UI calls the input controller; it does not implement language scoring.
- The language engine cannot call network APIs.
- Encrypted storage is exposed through a narrow repository interface.
- Sync code receives already-selected data records, encrypts them and sends envelopes. It has no API to inspect the live editor buffer.
- The relay handles bytes and protocol metadata only.
- React accesses the relay's management API; it never becomes a proxy for Android keystrokes.

## Failure behaviour

- Missing or corrupt optional language data falls back to the installed baseline dictionary and normal text entry.
- Suggestion errors never block key input or text commit.
- Storage errors disable learning and report a recoverable settings warning; they must not silently fall back to plaintext storage.
- Relay failure leaves local typing and settings fully functional.
- Companion failure does not affect keyboard availability.
- Key corruption or failed authentication must fail closed for protected data and provide a documented recovery path.

## Architecture invariants

1. No network call occurs in the per-key event path.
2. No plaintext typing buffer is owned by React or the relay.
3. No unencrypted persistent store contains personal dictionary entries, snippets or clipboard history.
4. The IME always classifies the editor before using context or learning.
5. Every committed edit is mediated through the current Android input connection.
6. Optional data packs cannot make the base keyboard unusable.
7. Encryption is mandatory and cannot be disabled by settings.
8. No payment, ads, analytics or tracking layer exists.

## References

The implementation follows Android's [input method guide](https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method), [InputMethodService API](https://developer.android.com/reference/android/inputmethodservice/InputMethodService), [Android Keystore](https://developer.android.com/privacy-and-security/keystore) and [cryptography guidance](https://developer.android.com/privacy-and-security/cryptography).
