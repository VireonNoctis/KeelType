# Product specification

- Product: KeelType
- Status: Accepted product direction; initial native direct-input slice implemented, full product in development
- Last reviewed: 2026-12-20

## 1. Vision

Build a complete Android text-input product that feels immediate, capable and dependable while using very little device storage and treating typed information as private by default.

KeelType is a keyboard first. Its settings, language tools, optional companion and synchronisation system exist to improve that keyboard; they must never become prerequisites for typing.

## 2. Product promises

1. **Always free.** No subscriptions, premium tiers, paid unlocks, in-app purchases, advertisements, sponsored suggestions or data monetisation.
2. **Local-first.** Ordinary typing, prediction, corrections, dictionaries and settings work offline.
3. **Encrypted by default.** Personal data persisted by KeelType is encrypted at rest. Data synchronised between devices is encrypted on the sending device and decrypted only on an authorised receiving device.
4. **No typing telemetry.** KeelType infrastructure never receives raw keystrokes, text surrounding the cursor, submitted messages, password-field content or voice recordings.
5. **Sensitive-field isolation.** Password and other sensitive fields never contribute to personal learning, clipboard history, snippets, suggestions or synchronisation.
6. **Small by construction.** The base keyboard excludes large bundled models, duplicate media, remote UI runtimes and unnecessary dependencies. Additional language data is modular.
7. **User control.** Users can inspect, clear, export, import, pause and revoke personal data or device access without a subscription or support intervention.

## 3. Product surfaces

### Android keyboard and settings

The Android application owns the input-method service, keyboard surface, input lifecycle, text editor integration, language engine, local personalisation, privacy controls, accessibility and encrypted local store.

The app must be usable without registration, network access, the companion or a relay account.

### React companion

A separate React + TypeScript web application owns two distinct surfaces: a visual design workbench for tokens, components, responsive previews and motion prototypes; and a companion for public documentation, optional pairing, device management and recovery. The workbench uses synthetic text only. The companion may show device names, pairing state, sync status and opaque storage metadata. Neither surface receives typed text, live editor context or decrypted personal records.

The web application is not bundled into the Android keyboard and must not sit in the keystroke path. Actual Android keyboard, onboarding and settings UI remain native Kotlin.

### Kotlin relay

A small Kotlin service transports and stores encrypted synchronisation envelopes. It is a blind relay, not a language service, user-content processor or analytics pipeline. Its storage and operational limits must be transparent. The keyboard remains fully functional when the relay is offline.

## 4. Core user journeys

### First launch

1. User opens KeelType settings and reads a plain-language privacy summary.
2. User enables the keyboard in Android system settings.
3. User selects KeelType as the active input method.
4. A guided check confirms layout, language and essential controls. The app opens Android-owned input-method settings for the user to enable KeelType, then opens the system input-method picker so the user can select it as the active keyboard.
5. No account, payment, microphone, camera, contacts, location or network permission is required for basic typing. Optional permissions are requested only when the user starts the feature that needs them.

### Ordinary typing

1. Android starts the input session and provides field metadata.
2. KeelType classifies the field and applies the relevant privacy policy.
3. The native keyboard displays the matching layout.
4. Input is processed in memory; local language assets provide corrections and candidates.
5. KeelType commits the user's chosen text through Android's input connection.
6. Only eligible, minimal personalisation signals may be stored locally, encrypted. Raw sentence history is not retained.

### Language change

The user switches between installed layouts instantly. Missing language packs are clearly identified and downloaded only after the user requests installation. Existing typing continues if a pack cannot be downloaded.

### Device pairing

The user starts pairing on an existing device, scans a short-lived pairing QR code on the new device, verifies the device identity and confirms the transfer. Keys are exchanged end-to-end. The relay sees only encrypted envelopes and minimal delivery metadata.

### Recovery or device revocation

The user uses their recovery material or an already authorised device to add a replacement device. A revoked device must not receive future updates. Revocation and key rotation must be explicit and confirmed.

## 5. Product constraints

- The system input method is native Android Kotlin using the platform IME APIs.
- The keyboard view must not depend on React, a WebView or a remote page.
- The language engine must have a lightweight deterministic baseline before optional ML models are introduced.
- Local personal data must be encrypted even when synchronisation is disabled.
- Encryption must not be configurable off.
- Synchronisation may be left unused; when active it is always end-to-end encrypted.
- No server may receive a plaintext recovery phrase, device private key or sync key.
- Remote content search is explicit and must not include surrounding typed text.
- The app must not silently forward audio to a cloud speech service.
- A device without supported on-device speech recognition may show voice input as unavailable for that language; it must not silently downgrade to cloud recognition.
- No monetisation SDK, analytics SDK, advertisement SDK or premium feature flag may be introduced.

## 6. Success measures

These are targets to measure on representative physical devices, not claims about an existing build:

- Fast, stable keyboard presentation after the system requests it.
- Immediate key feedback and predictable text editing.
- Suggestions never block direct text entry.
- Core typing works in airplane mode after installation.
- No plaintext typing data appears in logs, crash reports, analytics or relay requests.
- Sensitive-field regression tests prove that learning and history remain disabled.
- Every release reports base download size, installed size, language-pack size, memory use, startup latency, input latency and battery measurements.
- Users can clear local personalisation and revoke synchronised devices without contacting support.

## 7. Out of scope

- Replacing Android's system input framework or bypassing application field security.
- Reading arbitrary screen content or text from other applications.
- Cloud processing of typed text, message content or voice recordings.
- Advertising, behavioural profiling, engagement tracking or monetisation.
- A mandatory user account for normal typing.
- A large generative model bundled into the base installation.
- Silent clipboard monitoring or background microphone capture.

## 8. Acceptance rule

A feature is not complete because it renders. It must work across supported editor types, survive lifecycle changes, handle offline and error states, preserve accessibility, obey sensitive-field policy, avoid plaintext persistence and meet the performance budget. See [the feature catalogue](FEATURE_CATALOG.md) and [the roadmap](ROADMAP.md).
