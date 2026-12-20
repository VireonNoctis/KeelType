# Architecture

- Status: Phase 1 design/workbench and initial Phase 2 native direct-input IME implemented; language engine, encrypted storage and sync remain pending
- Last reviewed: 2026-12-20

## System overview

KeelType separates latency-critical native Android input from the web visual workbench, optional companion and ciphertext-only relay.

![KeelType system architecture](../assets/keeltype-architecture.svg)

The Android app owns everything that must happen while typing. React + TypeScript is used for visual design and the optional companion. Neither participates in character delivery to the focused editor.

## Runtime boundaries

| Boundary | Technology | Owns | Must not own |
| --- | --- | --- | --- |
| Android app | Kotlin + Android SDK | IME lifecycle, native keyboard UI, editor adapter, local language engine, encrypted store, onboarding/settings | Web runtime, server inference or typing analytics |
| Shared design source | Versioned token/motion data | Typography, colour roles, spacing, key geometry, motion and focus | Runtime UI or user content |
| Web application | React + TypeScript + Tailwind CSS | Visual workbench, keyboard prototypes, responsive previews, public docs, future pairing/device-management UI | Live keyboard rendering, editor access, typed content or decrypted data |
| 3D workbench preview | Three.js | Isolated keycap geometry study | Android dependency, IME runtime or per-key path |
| Language assets | Versioned data packs | Dictionaries, locale metadata and optional local model data | User text or runtime network requests |
| Relay | Kotlin server | Pairing coordination, ciphertext envelopes, bounded delivery metadata and abuse controls | Decryption keys, plaintext dictionaries, typed content or suggestions |
| Build tooling | Gradle, Node package tools and CI | Reproducible builds, token generation, pack validation and tests | Production secrets or user content |

## Android capability ownership

Start with one deliberately small Gradle application module. Organise source by capability and runtime responsibility:

| Area | Responsibility |
| --- | --- |
| IME service | InputMethodService lifecycle, editor sessions and registration |
| Keyboard | Native keys, candidate strip, toolbar, layouts and key states |
| Input | Touch, gestures, InputConnection adapter, composition and hardware events |
| Language | Local segmentation, dictionaries, scoring, autocorrect and swipe decoding |
| Features | Emoji, clipboard, media, snippets, voice, handwriting and writing tools |
| Settings/onboarding | Native preferences, first-run flow and Android settings/picker handoff |
| Accessibility | TalkBack, Switch Access, Morse and non-gesture alternatives |
| Privacy/security | Sensitive-field enforcement, incognito, key operations and authenticated encryption |
| Storage | Encrypted local repositories and migrations |
| Sync client | Record selection, device pairing, envelope encryption and relay communication |
| Platform adapters | Guarded OS API and device capability checks |

Feature-specific files stay near their owner. The editor adapter does not know how dictionaries are stored; the language engine has no Android UI or network dependency.

## Web design workbench and companion

The separate React + TypeScript application uses Tailwind CSS v4 as its only styling system. Its generated theme is compiled from shared token and motion inputs. The current workbench includes interactive keyboard prototypes, responsive phone/tablet/foldable previews, motion and reduced-motion controls, component states and token inspection. The optional authenticated companion remains future work.

Three.js is lazy-loaded only for the isolated keycap study. Its render loop pauses offscreen, when the page is hidden and when either the workbench or operating system requests reduced motion. GPU resources are disposed, and a static Tailwind fallback is rendered if WebGL is unavailable. Three.js is not part of Android dependencies.

The workbench uses synthetic preview text only. It cannot attach to Android InputConnection, read the device clipboard, receive messages or decrypt personal records. Shared token data is consumed by Tailwind and transformed to native Android resources at build time through scripts/generate_design.py; CI checks generated output for drift.

## Current native implementation

The launcher activity exposes Android's input-method settings page and system keyboard picker. It queries Android's enabled input-method list and selected default input method rather than assuming that a settings handoff succeeded.

The native service is registered with the system input-method binding permission and method metadata. It owns the keyboard view and active editor session, classifies EditorInfo, and sends direct tap input through the current InputConnection. The keyboard currently implements QWERTY and symbol layers, shift, space, backspace, editor actions and specialised numeric, date/time, phone, email and URI layouts. TYPE_NULL editors receive supported raw key events.

The field policy only permits transient surrounding-text access in known ordinary text fields without the no-personalised-learning flag; the current use is grapheme-aware backspace. Password, unknown and specialised fields do not expose surrounding editor text. No prediction, learning, clipboard history or personal-data persistence is active. The IME declares no network permission and does not transmit or retain typed content.

Repository CI has passed the repository validator, design-token tests, web browser/accessibility tests, React production build, Android API 36 compilation, field-policy JVM tests and debug APK assembly. Physical-device, OEM, API 26 and accessibility verification remains outstanding.


The production Android keyboard, onboarding and settings remain native Kotlin. No React Native, WebView, browser engine or remote page is part of the IME process.

## Input/data flow

The first three steps below describe the current direct-input slice; later stages remain target architecture:

1. **Implemented:** Android starts the IME and provides EditorInfo.
2. **Implemented:** KeelType classifies the field and chooses a safe keyboard layout.
3. **Implemented for tap input:** native key handling creates direct input actions. Swipe, voice and handwriting are not active.
4. **Future:** the local language engine receives only context approved by field policy.
5. **Implemented for direct input:** characters and editor actions are sent through the active InputConnection; composition/candidate handling remains future work.
6. **Future:** eligible personalisation signals are encrypted before persistence. No personalisation or typed-content storage is active.
7. **Future:** optional sync encrypts supported records on-device and sends opaque envelopes.

## Sync boundary

The client owns secrets and encrypts locally. Devices pair through an authenticated exchange. The relay accepts opaque envelopes over TLS and has no decryption key. Receiving devices validate/decrypt locally. Revocation prevents future delivery and advances key epoch. Network timing, IP and envelope size can still expose metadata; minimise and document it.

## Target repository layout

See [Project map](PROJECT_MAP.md) for the full file-level structure. The runtime roots are:

```text
android/          Native keyboard, IME, setup and settings
web/              Tailwind React design workbench and future companion
server/           Kotlin ciphertext-only relay
design/           Shared visual tokens and motion specifications
language-packs/   Versioned dictionaries and local models
assets/           Brand assets and accessible diagrams
docs/             Product, architecture, security and operations
scripts/          Validation, token generation, pack and release tooling
tests/            Cross-runtime and device acceptance tests
```

This is a destination map, not an instruction to create empty folders.

## Dependency and failure rules

- Platform adapters depend on domain interfaces; no UI dependency in language scoring.
- Language engine has no network client.
- Encrypted storage has no plaintext fallback.
- Sync receives selected records only; it has no API to inspect the live editor buffer.
- Relay processes bytes and protocol metadata only.
- React consumes safe design data and management metadata only.
- Optional pack/model failure never blocks direct input.
- Relay or companion outage leaves local typing available.
- Unsupported optional capabilities are hidden or marked unavailable, never shown as dead controls.

## Architecture invariants

1. No network request in the per-key event path.
2. No plaintext editor buffer in React or relay.
3. No unencrypted persistent store for personal dictionary, snippets or eligible clipboard history.
4. The IME classifies the editor before using context or learning.
5. All edits are mediated through the current input connection.
6. Optional data packs cannot make the base keyboard unusable.
7. Encryption is mandatory.
8. No ads, payments, analytics or tracking.
9. Web previews use synthetic data.
10. Shared design values have one canonical source and a verified native output.

## References

[Android input method guide](https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method) · [InputMethodService](https://developer.android.com/reference/android/inputmethodservice/InputMethodService) · [Android Keystore](https://developer.android.com/privacy-and-security/keystore) · [Cryptography guidance](https://developer.android.com/privacy-and-security/cryptography).