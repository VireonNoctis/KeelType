# Project map

- Status: Phase 1 foundations implemented; later runtime features remain planned
- Mapping reference: responsibility-first organisation from the Lemegeton v3 tree
- Last reviewed: 2026-12-01

This is the canonical map for future KeelType files. It is a target, not a request to create empty folders.

## Current repository state

The repository contains the documentation baseline, shared token/motion source, Python design generator, Tailwind-only React + TypeScript workbench, isolated Three.js preview and native Android application. The Android tree now also contains a registered native IME service, editor field policy and keyboard surface for direct tap input. Language intelligence, encrypted personal storage, relay and companion remain later phases.

## Target root

```text
KeelType/
├── android/                 Native Android application and IME
├── web/                     React visual workbench and companion
├── server/                  Kotlin ciphertext-only sync relay
├── design/                  Shared visual tokens and motion specs
├── language-packs/          Versioned language data and build tooling
├── assets/                  Brand and accessible documentation visuals
├── docs/                    Product, UX, architecture and engineering contracts
├── scripts/                 Validation, asset, pack and release tooling
├── tests/                   Cross-runtime and device acceptance tests
├── .github/                 CI, security automation and contribution templates
├── AGENTS.md                Binding product and engineering rules
├── README.md                Product entry point
├── scripts/validate.py      Repository contract checks
└── scripts/generate_design.py Cross-platform token generator
```

## Android source map

Start with one Gradle application module. Group source by capability and runtime responsibility; do not create a large generic layered architecture before multiple files justify it.

```text
android/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── kotlin/<namespace>/
│   │   │   ├── ime/             InputMethodService and session lifecycle
│   │   │   ├── keyboard/        Native keys, candidates, toolbar and layouts
│   │   │   ├── input/           Input actions, editor adapter and gestures
│   │   │   ├── language/        Local dictionaries, scoring and language packs
│   │   │   ├── features/        Emoji, media, clipboard, voice and writing tools
│   │   │   ├── settings/        Native settings and preferences
│   │   │   ├── onboarding/      First-run and OS keyboard setup guidance
│   │   │   ├── accessibility/   TalkBack, Switch Access and alternatives
│   │   │   ├── privacy/         Field policy, incognito and data controls
│   │   │   ├── security/        Keystore access and crypto boundary
│   │   │   ├── storage/         Encrypted local repositories
│   │   │   ├── sync/            Pairing and encrypted envelopes
│   │   │   └── platform/        Android API/device capability adapters
│   │   └── res/                 Native Android resources
│   ├── src/test/                JVM unit tests
│   └── src/androidTest/         Instrumented and IME tests
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
│   └── wrapper/gradle-wrapper.properties
└── gradle/libs.versions.toml
```

The final application ID and Kotlin namespace are not selected yet. Replace the `<namespace>` segment with the real package path before the first Android source commit; do not invent a package name in advance.

| Area | Owns | Does not own |
| --- | --- | --- |
| ime/ | Service callbacks, session lifecycle, IME registration | Language scoring or persistence |
| keyboard/ | Key geometry, rendering, candidate strip, toolbar | Editor access or dictionary algorithms |
| input/ | Input actions, gestures, InputConnection adapter, composition | Network or persistent user history |
| language/ | Segmentation, dictionary, ranking, autocorrect, pack loading | Android view classes or network clients |
| features/ | User-invoked emoji, media, clipboard, snippets, voice, handwriting and writing tools | Global IME lifecycle |
| settings/ | Preferences and navigation | Bypassing system-owned keyboard selection |
| onboarding/ | First-run state and OS handoff | Silently enabling/selecting the IME |
| accessibility/ | Accessible labels, focus, switch support and alternatives | Animation-only controls |
| privacy/ | Sensitive-field enforcement and incognito policy | Server inference |
| security/ | Keystore-backed key operations and authenticated encryption | Custom cryptographic primitives |
| storage/ | Encrypted local persistence and migrations | Plaintext fallback |
| sync/ | Selecting approved records, encryption and relay client | Access to live editor buffer |
| platform/ | Narrow runtime API/device adapters | Duplicated product rules |

Small capabilities can start as a file in their owning folder. Add subfolders only when related files/tests/adapters justify them.

## React + TypeScript web map

React is used for visual design and the companion. It is not embedded into the live Android keyboard.

```text
web/
├── src/
│   ├── generated/              Generated Tailwind theme (do not hand edit)
│   ├── studio/                 React workbench and lazy Three.js preview
│   ├── main.tsx                Workbench entry point
│   ├── app/                     Route entry points and page layouts
│   ├── design-system/
│   │   ├── components/          Reusable visual components
│   │   ├── icons/               Local SVG icon registry
│   │   ├── motion/              Motion primitives and controls
│   │   ├── studio/              Interactive visual design workbench
│   │   └── previews/            Synthetic keyboard/device previews
│   ├── companion/
│   │   ├── pairing/             Pairing and verification
│   │   ├── devices/             Device list, names and revocation
│   │   ├── sync/                Status and conflict views
│   │   └── recovery/            Recovery guidance
│   ├── components/              Web-only layout and navigation
│   ├── lib/                     Typed API clients and route utilities
│   └── types/                   Request and response contracts
├── public/                      Local fonts, icons and static assets
├── tests/                       Component, browser and accessibility tests
├── package.json
└── tsconfig.json
```

The workbench owns token editing, keyboard prototypes, responsive previews, component states, icon review and motion studies. Its sample text is synthetic and isolated. The companion owns public docs and optional sync/device management. It may show safe device labels and envelope state; it never receives typed content, decrypted dictionaries or clipboard history.

## Shared design source

```text
design/
├── tokens/                      Canonical colour, typography, spacing and shape values
└── motion/                      Durations, easing and reduced-motion behaviour
```

Token data is the single source of truth consumed by React and a build-time native resource generator. Generated CSS and Android resources are outputs, not separately maintained token sets.

## Kotlin relay map

```text
server/
├── src/main/kotlin/<namespace>/relay/
│   ├── api/                      HTTP boundary and request validation
│   ├── pairing/                  Short-lived pairing coordination
│   ├── devices/                  Opaque device records and revocation
│   ├── envelopes/                Ciphertext validation, ordering and delivery
│   ├── storage/                  Ciphertext persistence adapter
│   ├── security/                 Authentication, quotas and abuse boundaries
│   └── ratelimit/                Bounded request and pairing limits
└── src/test/                     Relay contract and security tests
```

The relay has no decryption keys, editor API, language engine, analytics or plaintext content processor.

## Language data map

```text
language-packs/
├── manifests/                    Versioned locale, layout and model manifests
├── sources/                      Provenance, licence and attribution records
└── tooling/                      Pack build, validation, signing and size reports
```

A pack manifest records stable ID, locale/script/layout, schema version, source licence, integrity hash/signature and compressed/installed size. Dictionaries and models are data assets, not generated source code.

## Documentation ownership

| Path | Canonical responsibility |
| --- | --- |
| docs/GETTING_STARTED.md | First run, enabling and selecting the keyboard |
| docs/APP_MAP.md | App surfaces, navigation, settings and toolbar |
| docs/PROJECT_MAP.md | This source map and file ownership |
| docs/DESIGN_SYSTEM.md | Monochrome visual language, workbench and motion |
| docs/DEVICE_SUPPORT.md | OS support, form factors and capability fallback |
| docs/FEATURE_CATALOG.md | Complete planned feature and acceptance inventory |
| docs/ARCHITECTURE.md | Runtime boundaries and data flow |
| docs/INPUT_PIPELINE.md | Editor lifecycle and field policy |
| docs/LANGUAGE_ENGINE.md | Local engine and language-pack contract |
| docs/PRIVACY.md / SECURITY_MODEL.md | Data inventory and threat model |
| docs/ENCRYPTED_SYNC.md | Pairing, envelopes, recovery and revocation |
| docs/PERFORMANCE.md | Latency, memory, storage and battery |
| docs/ACCESSIBILITY.md | Accessibility and internationalisation |
| docs/ROADMAP.md | Phased implementation and release gates |
| docs/PROJECT_SETUP.md | Developer setup and build checklist |
| docs/REFERENCES.md / DIAGRAMS.md | Technical sources and diagram rules |
| docs/DECISIONS/ | Accepted and proposed ADRs |
| scripts/ | Validation, token, pack and release tooling |
| tests/ | Cross-runtime, device, accessibility and security tests |

## Dependency direction and path rules

- React uses one configured source alias; do not accumulate ../../../../ imports.
- Kotlin uses the declared package namespace and capability ownership; avoid generic Helpers, Utils or Misc folders.
- Server routes validate and delegate to narrow service interfaces.
- Android language code has no network dependency.
- Web code cannot import Android source or server storage internals.
- The relay cannot import UI, language or editor code.
- Shared design tokens are data contracts, not a shared React runtime.
- Tests follow the runtime they execute. Root tests cover only genuine cross-runtime acceptance.

## Existing path → destination

| Responsibility | Canonical destination |
| --- | --- |
| IME service and lifecycle | `android/app/src/main/kotlin/<namespace>/ime/` |
| Key drawing, toolbar and layouts | `android/app/src/main/kotlin/<namespace>/keyboard/` |
| InputConnection, composition and gestures | `android/app/src/main/kotlin/<namespace>/input/` |
| Dictionaries, prediction and autocorrect | `android/app/src/main/kotlin/<namespace>/language/` |
| Clipboard, emoji, media, voice and writing tools | `android/app/src/main/kotlin/<namespace>/features/` |
| Setup and settings | `android/app/src/main/kotlin/<namespace>/onboarding/` and `settings/` |
| Local encryption and personal records | `android/app/src/main/kotlin/<namespace>/security/` and `storage/` |
| React prototypes | web/src/design-system/studio/ |
| Shared visual values | design/tokens/ and design/motion/ |
| Pairing and device screens | web/src/companion/ |
| Ciphertext relay | `server/src/main/kotlin/<namespace>/relay/` |
| Pack manifests and licences | language-packs/manifests/ and sources/ |
| Cross-runtime and device tests | tests/ |

These are destination rules, not a bulk-move instruction. Record current path, dependencies and import impact before moving any real implementation.

## Folder admission rule

Create a directory only when its first real file belongs there. Each folder needs a clear owner, dependency direction and reason to exist. Do not add empty folders, one-file abstraction layers or a generic utils bucket. Keep the tree readable and normally no more than four meaningful levels below a runtime root.
