# Device support

- Status: proposed policy; physical-device verification pending
- Last reviewed: 2026-12-01

## Platform targets

| Setting | Proposal | Meaning |
| --- | --- | --- |
| Minimum Android | Android 8.0 / API 26 | Baseline OS for the first supported release |
| Target Android | Android 17 / API 37 | Planning target as of 2026-12-01; re-verify at release |
| Form factors | Phones, tablets and foldables | Responsive layout rather than a phone-only fixed keyboard |
| Input hardware | Touch, stylus and optional physical keyboard | Coexistence and capability-specific support |
| Network | Offline-first | Basic input and installed languages do not require connectivity |

These are planning values, not verified compatibility claims. Publish a supported-device matrix only after testing release builds on physical devices.

## Compatibility contract

The baseline keyboard must support IME startup, text commit, QWERTY, core numeric/symbol layouts, email/URL/phone/password modes, shift, caps lock, space, backspace, punctuation, editor actions, local baseline language assets, encrypted preferences, TalkBack labels and non-gesture access to essential controls.

Optional features require runtime capability checks, installed packs and explicit user choice. Never infer support from a device marketing name or API number alone.

## Capability gates

| Feature | Gate and fallback |
| --- | --- |
| Glide typing | Compatible local language model and device budget; tap typing always available |
| Advanced prediction | Compatible installed pack; typing remains independent |
| Code-switching | Required language packs; otherwise user switches manually |
| Voice | An on-device recogniser for the selected locale; no cloud fallback |
| Handwriting | Compatible local recognition data and platform/in-app support |
| Sign-to-text | Explicit camera start, local model and visible recording state |
| Translation/writing tools | Downloaded local model within memory/storage budget |
| GIF/sticker/inline search | Enabled provider and network; only explicit query is sent |
| Floating/split layouts | Window size, posture and system insets; docked layout remains |
| Haptics/sound | Hardware and OS settings; visual feedback remains |
| New platform APIs | Guarded adapters and fallback; never required for API 26 baseline |

## Physical device matrix

Before a release, include:

1. Minimum-OS Android API 26 phone.
2. Older mid-range device with limited RAM/storage and slower CPU.
3. Current Android reference phone.
4. Manufacturer-customised Android device (including a Samsung settings/picker variant).
5. Large phone and one-handed reachability.
6. Tablet in portrait, landscape, split-screen and with physical keyboard.
7. Foldable in folded/unfolded posture and during resize.
8. TalkBack, Switch Access, large text, high contrast and reduced motion.
9. RTL and non-Latin script locale.
10. Airplane mode, interrupted pack download and sync/provider failures.

Sample multiple OEMs. One tested device cannot prove universal OEM compatibility.

## Older/low-memory behaviour

- Do not load optional models during IME startup.
- Load only active language data and bounded supporting caches.
- Keep large packs outside the base install.
- Release speech, handwriting and media resources when panels close.
- Basic typing must not require GPU, high refresh rate or hardware-backed key storage.
- Reduce optional effects before reducing key size, disabling accessibility or delaying input.
- If protected storage fails, disable learning/persistence; never write plaintext.

## Release support declaration

Every release publishes minimum/target SDK, tested OS levels and device models, language/layout pack coverage, feature availability, ABI support where applicable, OEM-specific issues, RTL/accessibility status and measured download/install size, memory, latency and battery impact. “Works on every Android device” is not an acceptable claim.
