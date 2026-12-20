# KeelType

> Your words. Your device. Your privacy.

KeelType is a lightweight, privacy-first Android keyboard built around fast native input, useful language tools, broad customisation and strict data boundaries. It is designed to work offline, keep personal data encrypted on-device and synchronise supported settings through end-to-end encryption.

KeelType is **free for everyone**. There are no subscriptions, paid tiers, premium features, advertisements or in-app purchases.

<figure>
  <img src="assets/keeltype-architecture.svg" alt="KeelType architecture showing the native Android keyboard, encrypted local data, React workbench and ciphertext-only relay." />
  <figcaption>Separate runtimes. One local-first product. The relay never receives plaintext typing data.</figcaption>
</figure>

> **Project status:** Phase 0 documentation is complete. Phase 1 provides the React workbench and native app shell. The first Phase 2 Android slice now registers a native IME with direct tap input, field-aware layouts and Android-owned enable/select flows. CI and physical-device verification are pending; prediction, personal storage, sync and the companion remain in development.

## Product commitments

- Native Kotlin Android input method. No React Native runtime or embedded web application in the keyboard.
- Offline typing, dictionaries, autocorrect and prediction.
- Personal data encrypted at rest by default.
- End-to-end encryption is mandatory for every synchronised personal-data payload.
- No raw keystrokes, surrounding text, voice recordings or typed content are sent to KeelType infrastructure.
- Sensitive fields disable learning and history.
- No advertising, tracking, paid features, subscriptions or data monetisation.
- Small base installation; dictionaries and advanced models are modular downloads.
- The separate React + TypeScript web application uses Tailwind CSS v4 exclusively. Three.js is isolated to a lazy, reduced-motion-aware keycap preview. Neither web technology is in the keyboard input path.

## Planned capabilities

A full keyboard experience is in scope: multilingual layouts, suggestions, autocorrect, next-word prediction, swipe typing, punctuation and editing gestures, emoji search, stickers and GIFs, clipboard tools, snippets, voice input, handwriting, themes, accessibility and device synchronisation. The complete inventory and delivery status live in [the feature catalogue](docs/FEATURE_CATALOG.md).

## Architecture at a glance

| Runtime | Technology | Responsibility |
| --- | --- | --- |
| Android application | Kotlin, Android SDK | Native keyboard, settings, local language engine and encrypted local data |
| Web workbench | React, TypeScript, Tailwind CSS | Visual system, component prototypes, responsive previews and motion studies |
| 3D preview | Three.js | Isolated workbench keycap geometry study; never in Android runtime |
| Future companion | React, TypeScript, Tailwind CSS | Documentation, device pairing and management |
| Sync relay | Kotlin server | Stores and delivers opaque encrypted envelopes; never decrypts them |
| Language assets | Versioned data packs | Dictionaries, language metadata and optional on-device models |

The keyboard must remain useful when the companion, relay or network is unavailable. See [architecture](docs/ARCHITECTURE.md), [input processing](docs/INPUT_PIPELINE.md) and [encrypted synchronisation](docs/ENCRYPTED_SYNC.md).

## Documentation

- [Getting started](docs/GETTING_STARTED.md) — first launch, enabling KeelType and selecting it as the active keyboard.
- [App map](docs/APP_MAP.md) — settings, keyboard toolbar and web surfaces.
- [Project map](docs/PROJECT_MAP.md) — target folders, file ownership and dependency boundaries.
- [Design system](docs/DESIGN_SYSTEM.md) — monochrome visual language, Tailwind workbench and animation rules.
- [Device support](docs/DEVICE_SUPPORT.md) — Android versions, form factors and capability fallbacks.
- [Product specification](docs/PRODUCT_SPEC.md) — goals, constraints and acceptance criteria.
- [Feature catalogue](docs/FEATURE_CATALOG.md) — complete planned keyboard capabilities.
- [Input pipeline](docs/INPUT_PIPELINE.md) — how a field is classified and text is processed.
- [Security model](docs/SECURITY_MODEL.md) — threat model, key handling and protected boundaries.
- [Privacy model](docs/PRIVACY.md) — data inventory and network policy.
- [Encrypted synchronisation](docs/ENCRYPTED_SYNC.md) — pairing, encrypted payloads, recovery and revocation.
- [Language engine](docs/LANGUAGE_ENGINE.md) — local prediction and modular language packs.
- [Performance budgets](docs/PERFORMANCE.md) — storage, latency, memory and battery targets.
- [Accessibility](docs/ACCESSIBILITY.md) — input, visual, motor and language requirements.
- [Roadmap](docs/ROADMAP.md) — delivery sequence and release gates.
- [Architecture decisions](docs/DECISIONS/README.md) — accepted and pending decisions.
- [Reference notes](docs/REFERENCES.md) — primary platform and design documentation.

## Repository setup

See [Android setup](android/README.md), [web workbench](web/README.md) and [the implementation checklist](docs/PROJECT_SETUP.md). Generate shared design outputs with python3 scripts/generate_design.py; verify them with python3 scripts/generate_design.py --check.

The current repository contract check is:

```bash
python3 scripts/validate.py
```

## Design direction

Minimal, readable, responsive and accessibility-led. The keyboard itself prioritises touch accuracy, legibility and low latency over decorative effects. Repository diagrams use the custom monochrome profile in [Diagram standards](docs/DIAGRAMS.md). No Google Fonts, external diagram assets or decorative diagram shadows.

## Licensing

No software licence has been selected yet. Until a licence is added, do not assume that this repository grants permission to reuse, modify or distribute its contents. Free use of the eventual application does not by itself choose an open-source licence.