# App map

- Status: full application information architecture remains a target; native launcher setup and initial IME surface are implemented
- Last reviewed: 2026-12-20

## Product surfaces

| Surface | Runtime | Purpose |
| --- | --- | --- |
| Live keyboard | Native Android IME | Text entry, editing, candidates, layouts and quick tools |
| Android app | Kotlin | Onboarding, keyboard settings, language management, privacy, accessibility and local storage controls |
| Visual design workbench | React + TypeScript | Design tokens, component previews, interactive keyboard prototypes, device previews and motion review |
| Web companion | React + TypeScript | Public docs, optional pairing, device management, sync status and recovery |
| Sync relay | Kotlin server | Ciphertext-only envelope storage and delivery |

## Current build

The Android launcher currently provides two system-owned setup actions: open keyboard settings to enable KeelType, then show Android's input-method picker to select it. Enabled and active state are read back from Android when the app resumes.

The live keyboard currently supports direct tap typing through QWERTY and symbols, shift, space, backspace and editor actions. Numeric, date/time, phone, email and URI fields receive specialised layouts. Candidate suggestions, prediction, media panels, clipboard, personalisation and the other settings surfaces below are not implemented yet.

Only the native IME participates in Android's InputConnection. Web applications are separate runtimes.

## First-run navigation

```text
Welcome
└── Privacy summary
    └── Language and layout selection
        └── Enable KeelType (Android settings)
            └── Select KeelType (Android system picker)
                └── Basic typing check
                    └── Essential preferences
                        └── Keyboard ready
                            └── Optional feature setup
```

Android's enabled/selected state is verified from the operating system. See [Getting started](GETTING_STARTED.md) for handoff, fallbacks and error cases.

## Android settings home

```text
Settings home
├── Keyboard and appearance
│   ├── Layout, key size, height and width
│   ├── Theme, surfaces and key shape
│   ├── Toolbar and quick actions
│   ├── Sound, haptics and key preview
│   └── One-handed, floating and split modes
├── Languages and layouts
│   ├── Installed languages and add/remove
│   ├── Regional layout, script and transliteration
│   ├── Language order and switching
│   └── Language-pack storage
├── Typing assistance
│   ├── Suggestions, next-word prediction and spellcheck
│   ├── Autocorrect, grammar and punctuation
│   ├── Personal dictionary and shortcuts
│   └── Learning and personalisation
├── Gestures and editing
│   ├── Glide typing and sensitivity
│   ├── Cursor, selection and word deletion
│   └── Editing actions and gesture alternatives
├── Emoji and media
│   ├── Emoji search, recents and favourites
│   ├── Variations, combinations, kaomoji and symbols
│   └── Sticker packs, GIF providers and cache
├── Clipboard and snippets
│   ├── Recent and pinned clips
│   ├── Smart extraction and paste
│   ├── Retention and clear controls
│   └── Text snippets and phrase expansion
├── Voice and handwriting
│   ├── Voice typing, punctuation and correction
│   ├── Language/recognition availability
│   └── Finger and stylus handwriting
├── Translation and writing tools
│   ├── Translate and compare alternatives
│   ├── Proofread and rephrase
│   ├── Tone, shorten and elaborate
│   └── Preview, apply and undo
├── Accessibility
│   ├── TalkBack, Switch Access and focus
│   ├── Morse and alternative input
│   ├── Large keys, high contrast and reduced motion
│   └── Non-gesture alternatives
├── Privacy and security
│   ├── Sensitive fields and incognito
│   ├── Personalisation and history controls
│   ├── Clear local data and encryption status
│   └── Permissions and data boundaries
├── Sync and devices
│   ├── Pair and verify device
│   ├── Device list and revocation
│   ├── Sync status, pause and conflicts
│   └── Recovery and key rotation
└── About and support
    ├── Version, licences and help
    ├── Privacy/security information
    └── Feedback and safe diagnostics
```

Settings belong near their owning capability. Do not scatter one toggle across several screens.

## Live keyboard regions

1. **Toolbar:** configurable shortcuts for search, translation, clipboard, emoji/media, voice, handwriting, writing tools, snippets and settings.
2. **Candidate strip:** ranked suggestions, corrections and next-word candidates. Updates cannot block key presses or steal focus.
3. **Primary key area:** language-specific letters, number/symbol layers and alternate characters.
4. **Bottom action row:** shift, layer switch, emoji/language switch, spacebar, punctuation, backspace and editor action.
5. **Context panels:** emoji, GIF, sticker, clipboard, snippets, translation, voice, handwriting and writing tools. Every panel provides an obvious return-to-keyboard action.

The editor's InputType and IME options choose email, URL, phone, numeric, search, password and other layouts. Sensitive/unknown fields disable learning and contextual personalisation.

## Quick-action catalogue

Search, translate, clipboard, emoji/symbols, GIF/stickers, voice input, handwriting, writing tools, snippets and settings. Only supported/installed actions are active; no dead toolbar buttons. More actions remain discoverable through a labelled panel.

## Web companion

Public documentation, product/setup guide, supported devices, feature catalogue, security, accessibility, releases and status. Optional device pages cover pairing, device identity, safe device labels, confirmed sync state, supported conflicts, pause/resume, revocation and recovery. Never show typed text, clipboard content, decrypted dictionaries, passwords, audio or message history.

## React visual workbench

- **Tokens:** monochrome palette, typography, spacing, key dimensions, borders and focus.
- **Components:** keys, candidate chips, toolbar items, panels, dialogs, toggles, settings rows and empty/loading/error states.
- **Keyboard studio:** interactive QWERTY, symbols, numbers, emoji, clipboard and handwriting prototypes.
- **Device previews:** compact/large phone, tablet, foldable, landscape, scaled text and RTL frames.
- **Motion lab:** key feedback, candidate transitions, toolbar expansion, panel transitions and onboarding.
- **Accessibility preview:** large targets, contrast, screen-reader labels, reduced motion and focus order.
- **Export review:** validate that tokens can become native resources without shipping web runtime code in Android.

Preview text is synthetic. The workbench cannot connect to a real editor, access a device clipboard or store user typing.

## Global interaction states

Define relevant default, pressed, focused, disabled, loading, empty, saved, error, offline, permission-denied and unsupported-capability states. Never rely on colour, animation or shape alone to communicate meaning.
