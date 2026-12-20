# Feature catalogue

- Status: comprehensive target capability contract; initial Phase 2 input slice implemented
- Scope: full Android keyboard and companion capability surface
- Last reviewed: 2026-12-20

This is the canonical feature inventory. The implementation snapshot below records the current native slice; all other capabilities remain planned until source, tests and release evidence exist.

## Implementation snapshot

**Implemented in source:** registered native InputMethodService; QWERTY and symbol entry; shift, space, backspace and editor actions; number, date/time and phone layouts; email and URI key variants; password/unknown-field isolation; Android settings handoff and active-keyboard status; field-policy JVM tests.

**Not implemented or released:** prediction, suggestions, autocorrect, dictionaries, personalisation, encrypted local storage, clipboard history, swipe typing, voice, handwriting, media, pairing, sync and the web companion. The initial IME stores no typed content and has no network permission. Repository CI has passed, including Android compilation, JVM field-policy tests and debug APK assembly on API 36; physical-device and OEM results remain pending.

## Availability classes

- **Core:** required for dependable first public use.
- **Full:** required for the complete keyboard capability surface.
- **Advanced:** delivered when local models, licensing, hardware and platform APIs permit.
- **Capability-gated:** displayed only when the OS, locale, pack, recogniser or hardware supports it.

KeelType is always free. No paid features, subscriptions, advertisements, sponsored suggestions or data monetisation.

## 1. Layouts and key behaviour

| Capability | Priority | Expected behaviour |
| --- | --- | --- |
| QWERTY | Core | Familiar Latin layout with stable geometry |
| QWERTZ and AZERTY | Core | Correct regional key ordering and punctuation |
| Regional/script layouts | Full | Locale-specific punctuation, diacritics, numerals and native scripts |
| Numeric/phone pads | Core | Editor-aware number, decimal and dialling layouts |
| Symbols and punctuation | Core | Currency, mathematical, typographic and special symbols |
| Long-press alternates | Core | Accents, diacritics, alternate symbols and secondary actions |
| Number row | Core | Independently configurable |
| Shift/caps lock | Core | Field-aware capitalisation and clear state |
| Key preview/repeat | Full | Configurable press preview, repeat delay and repeat rate |
| Email, URL, search, phone | Core | InputType-specific symbols and action labels |
| Password | Core | Secure layout with no contextual learning or personalisation |
| One-handed/resized | Full | Left/right alignment, width and height controls |
| Floating/compact | Full | Draggable compact layout with safe bounds and dock control |
| Split/tablet | Full | Wider or split layout and posture-aware resizing |
| Foldable/landscape | Full | Stable reflow on window, orientation and posture changes |
| Physical keyboard | Full | Coexists without duplicate key events |

## 2. Text entry and editing

Tap typing, composing text, character/word deletion, correction undo, cursor movement via spacebar and accessible controls, text selection, select-all, cut/copy/paste, editor actions (Search/Send/Next/Done/Enter), newline handling, smart spacing, double-space punctuation, sentence capitalisation, Unicode grapheme-safe deletion, emoji sequence handling, and undo/redo where the host editor supports it.

## 3. Suggestions and language intelligence

- Ranked candidate suggestions and next-word prediction.
- Optional inline composition/phrase completion, shown as a distinct preview the user can accept or dismiss; never auto-inserted.
- Personalised suggestions are limited to explicitly enabled, eligible local signals. Do not inspect or learn from entire conversations.
- Conservative local autocorrect with one-step undo.
- Local spell checking, grammar and punctuation assistance.
- Personal dictionary: add, edit, remove and export eligible words.
- Text shortcuts, abbreviations and phrase expansion.
- Local personalisation using minimal word-level signals from eligible fields.
- Per-language dictionaries, regional variants and script-aware layouts.
- Multiple active languages, language detection and code-switching.
- Transliteration from supported romanised input to native scripts.
- Accents, diacritics, technical vocabulary and specialist dictionaries.
- Candidate rejection and controls for each suggestion category.
- Clear learned data and disable personalisation without losing ordinary typing.

All intelligence is local. No raw sentence history or editor text is sent to a server. Optional models are modular packs; suggestion failures never delay direct input.

## 4. Glide, gestures and shortcuts

Swipe/glide typing, optional visible trace, gesture sensitivity, word deletion gesture, spacebar cursor movement, long-press alternates, punctuation shortcuts, configured key gestures, and conflict prevention with host scrolling/selection/stylus/accessibility. Every essential gesture has a non-gesture alternative. Tap entry is always available and independent.

## 5. Emoji, symbols and media

- Emoji grid, categories, local search, recents and favourites.
- Skin-tone, gender and sequence variations where Unicode supports them.
- Emoji combinations and mashups (an Emoji-Kitchen-style local composition surface), kaomoji, mathematical and special symbols.
- Sticker packs with preview, install, remove and cache controls.
- GIF discovery with preview and explicit provider selection.
- Emoji suggestions from explicit tokens and local language state.

External media providers receive only the explicit query and minimum request metadata. They never receive surrounding text, message history, contact names or inferred intent. Media panels are optional and cannot block typing.

## 6. Clipboard and smart paste

User-opened clipboard panel, current clip, bounded recent history, pin/unpin, preview, paste, delete and clear-all. Optional local smart extraction identifies items such as email addresses, URLs, telephone numbers, dates/times, addresses and numeric values, allowing the user to paste a selected value from a larger copied block. Retention is configurable and eligible history is encrypted.

Clipboard access is user-initiated. Never silently poll/mirror the clipboard, bypass Android sensitivity metadata, preview protected data, learn from clipboard content or retain sensitive clipboard entries.

## 7. Voice input

Explicit microphone action, visible active state, start/stop/cancel, on-device speech-to-text, automatic punctuation/language detection where supported, multilingual recognition where the device and locale support it, correction of misheard words, spoken punctuation/basic commands, and immediate return to tap typing when recognition ends. Optional local speech cleanup can remove filler words and restarts while preserving the intended wording, only after the user previews or accepts the result. Voice-operated writing-tool commands may invoke proofread, rephrase, tone changes, emojify, shorten, elaborate, next/previous suggestion and apply actions when a compatible on-device model supports them.

No background microphone capture, saved audio or silent cloud fallback. Voice is optional and cannot be required for setup or basic typing.

## 8. Handwriting and stylus

Finger and stylus handwriting modes, stroke preview, local recognition, candidate alternatives, clear/undo/re-recognise, word spacing, punctuation assistance, Android handwriting APIs when supported, and in-app local fallback when available. Tap and keyboard entry remain available.

## 9. Translation and writing assistance

Local translate-as-you-type preview, source/target selection, translation alternatives, offline translation packs, proofread for spelling/grammar/punctuation, rephrase, neutral/friendly/professional tone alternatives, shorten, elaborate, suggested completions and optional emojify. Each result is previewed; the user explicitly inserts/replaces it and can undo. No plaintext text is sent to a KeelType server. If no compatible local model is installed, show unavailable rather than sending the text remotely.

## 10. Inline search and sharing

User-opened search panel, independently entered query, provider selection, result categories, preview before insertion, share title/link/media where supported, clear query and close. Optional local search history requires opt-in and provides a clear-history action. Never reuse focused editor content as a query.

## 11. Personalisation and visual controls

System/light/dark monochrome themes, accessible high contrast, optional grayscale backgrounds after contrast checks, key geometry and spacing, height/width/alignment, one-handed/floating/split layouts, toolbar order/visibility, number row, emoji/language key visibility, key preview, sound, haptic strength, per-language layouts and reset-to-default. Customisation never becomes a paid feature or uncontrolled colour system.

## 12. Accessibility and alternate input

TalkBack labels/announcements, logical focus, Switch Access, external switches, Morse layout, select-to-speak compatibility, large targets, font scaling, high contrast, reduced motion, sound/haptics respecting system settings, RTL and bidirectional text, locale-aware numerals/punctuation/shaping, and touch/stylus/physical-key alternatives. Sign-to-text is a separate advanced, locale-specific mode (for example, supported sign-language-to-text recognition): explicit camera activation, on-device model, visible capture state, a clear stop action and no background camera use. It is not a universal sign-language translator and is unavailable when the exact language/model is unsupported.

## 13. Settings and companion

Native Settings sections: Keyboard and appearance; Languages and layouts; Typing assistance; Gestures and editing; Emoji/media; Clipboard/snippets; Voice/handwriting; Translation/writing tools; Accessibility; Privacy/personalisation; Storage/language packs; Sync/devices; About/licences/help.

React + TypeScript web surfaces: visual design workbench, public documentation, device pairing and identity, safe device labels, confirmed sync state, pause/resume, supported conflict views, revocation and recovery. No typed content, clipboard history or decrypted personal data enters web state.

## 14. Privacy, security and explicit non-features

Mandatory encrypted local personal data, mandatory E2EE for sync, sensitive/unknown-field fail-closed policy, incognito, clear data, local-only voice/writing intelligence, explicit external queries, user-controlled device pairing/revocation, and a ciphertext-only relay.

KeelType will not add ads, subscriptions, paid tiers, in-app purchases, sponsored suggestions, behavioural profiling, third-party typing analytics, cloud typing inference, silent clipboard monitoring, background microphone/camera capture, forced account creation for local typing or dark patterns that obstruct data deletion/revocation.

## 15. Acceptance contract

A feature is accepted only with an owning module and platform boundary; positive, lifecycle, error, cancellation, offline and unsupported-capability tests; accessibility and reduced-motion review; sensitive-field/privacy regression tests; storage/memory/latency/battery measurements where relevant; provenance/licence review for packs; user-visible enable/disable/clear/undo controls where applicable; and release notes backed by real device evidence.
