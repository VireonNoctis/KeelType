# Feature catalogue

This catalogue defines the intended capability surface. It is a product backlog and acceptance contract, not a statement that the features already exist.

Priority meanings:

- **Core:** required for the first dependable public keyboard.
- **Extended:** required for a complete feature set after the core is stable.
- **Advanced:** included in the product direction, delivered when device, language, licensing and storage constraints are satisfied.

## 1. Keyboard and layout

| Capability | Priority | Expected behaviour |
| --- | --- | --- |
| QWERTY layout | Core | Familiar full-size Latin layout with consistent key geometry. |
| QWERTZ and AZERTY | Core | Correct regional key ordering and punctuation. |
| Numeric and symbol layers | Core | Dedicated number/symbol layouts with predictable return behaviour. |
| Long-press alternates | Core | Secondary characters, accents, symbols and common punctuation. |
| Number row | Core | Independently configurable without making the keyboard unstable. |
| Language-specific layouts | Core | Layout, casing, punctuation and diacritics match the selected language. |
| Landscape layout | Core | Reflows for landscape and split-screen editor sizes. |
| Tablet and foldable layouts | Extended | Wider layouts, optional split keyboard and posture-aware resizing. |
| One-handed mode | Extended | Left/right alignment and width adjustment. |
| Floating keyboard | Extended | User-positionable compact keyboard with safe drag bounds. |
| Custom key height and spacing | Extended | Size controls with readable labels and minimum touch targets. |
| Hardware keyboard support | Extended | Correct handling of physical key events without duplicating text. |
| Numeric, phone, email and URL modes | Core | Layout changes based on editor input class and action options. |
| Caps Lock and shift state | Core | Clear state, caps-lock behaviour and field-aware capitalisation. |
| Key preview | Core | Optional visual press preview; disabled in secure or privacy-sensitive modes when appropriate. |

## 2. Text entry and editing

| Capability | Priority | Expected behaviour |
| --- | --- | --- |
| Tap typing | Core | Low-latency, reliable character entry. |
| Swipe / glide typing | Extended | Word path recognition with a visible trace and correction controls. |
| Gesture deletion | Extended | Configurable word or character deletion without accidental large edits. |
| Cursor control | Core | Spacebar drag or dedicated controls move the insertion point precisely. |
| Selection controls | Core | Select, extend selection and select all where the editor supports them. |
| Cut, copy and paste | Core | Use Android clipboard contracts and preserve system privacy signals. |
| Undo and redo | Extended | Available only where the editor connection can safely support it. |
| Composing text | Core | Use composing-region APIs for candidates and corrections before committing. |
| Capitalisation | Core | Sentence, word and character capitalisation based on editor flags and user preference. |
| Punctuation assistance | Core | Configurable spacing, punctuation insertion and double-space behaviour. |
| Text toolbar | Core | Contextual editing, clipboard, snippets and language actions. |
| Multi-line editing | Core | Correct enter/action key behaviour for messages, search, notes and forms. |
| Replace / correction undo | Core | Revert an automatic correction without losing the user's intended word. |

## 3. Language intelligence

| Capability | Priority | Expected behaviour |
| --- | --- | --- |
| Spell checking | Core | Local dictionary checks for supported installed languages. |
| Autocorrect | Core | Conservative corrections with a clear undo path. |
| Candidate suggestions | Core | Multiple ranked alternatives that never block direct entry. |
| Next-word prediction | Core | Local context prediction without uploading text. |
| Personal dictionary | Core | User-managed words, names, abbreviations and custom spellings. |
| On-device personalisation | Core | Learns limited word-level signals from eligible non-sensitive fields. |
| Multilingual typing | Core | Multiple active languages with user-controlled language switching. |
| Code-switching | Extended | Recognises mixed-language text without forcing a single-language correction. |
| Transliteration | Extended | Converts supported romanised input into native scripts locally. |
| Accent and diacritic support | Core | Long-press and language-aware suggestions for accented characters. |
| Grammar assistance | Advanced | Local, opt-in rules or downloaded models; suggestions remain editable. |
| Tone and style controls | Advanced | Local rewriting suggestions with explicit user selection. |
| Translation | Advanced | On-device packs where quality and size allow; never silently upload text. |
| Emoji prediction | Extended | Local suggestions from explicit typed tokens and current language. |
| Developer / technical vocabulary | Extended | Optional technical dictionaries and punctuation layouts. |

## 4. Gestures and shortcuts

- Swipe across keys to enter supported words.
- Swipe from backspace to delete a word or selected range, with a reversible preview.
- Drag the spacebar to move the cursor.
- Swipe or long-press designated keys to enter secondary symbols.
- Long-press punctuation for alternate marks.
- Configure gesture sensitivity, activation thresholds and haptics.
- Avoid conflicting gestures with the host application's scrolling, selection or stylus behaviour.
- Provide a non-gesture path for every essential action.

## 5. Emoji, stickers and expressive input

- Emoji grid, categories, recents and favourites.
- Emoji search that uses only the explicit search query.
- Skin-tone and supported variation selectors.
- Kaomoji, symbols, mathematical characters and special punctuation.
- User-installed sticker packs.
- GIF discovery through local packs and explicitly selected providers.
- Sticker and GIF previews before insertion.
- Provider adapters must not receive text surrounding the cursor, current messages, contact names or inferred conversation context.
- Network-backed media remains optional and never affects ordinary typing or keyboard startup.
- Media assets are downloaded on demand, cache sizes are bounded and users can clear them.

## 6. Clipboard and snippets

- User-opened clipboard panel with clear source and paste actions.
- Local recent-item history with an explicit retention window and clear-all control.
- Encrypted persistence for eligible clipboard items.
- Sensitive clipboard content is not previewed, learned from or retained.
- No silent background polling or clipboard mirroring.
- Text snippets, abbreviations, templates and phrase expansion.
- User-managed personal dictionary and custom shortcuts.
- Export/import uses encrypted archives and explicit user action.

Clipboard history is a privacy-sensitive feature. It must be implemented against current Android clipboard behaviour and must never override the host app's sensitivity metadata.

## 7. Voice and handwriting

- Voice-input control with visible recording state and immediate stop/cancel.
- On-device speech recognition when Android reports it is available for the device and selected locale.
- No automatic cloud fallback and no upload to KeelType infrastructure.
- Audio is transient and never stored as a recording by KeelType.
- Stylus handwriting mode, stroke recognition and correction controls.
- Platform handwriting integration where available; Android 14+ handwriting APIs are capability-gated.
- Handwriting recognition packs may be installed separately and must obey the same storage and privacy rules.
- Touch, keyboard and accessibility alternatives remain available.

## 8. Personalisation and visual settings

- Light, dark and system theme.
- High-contrast theme and accessible key labels.
- Key shape, border, surface, spacing and height controls.
- Optional restrained colour accents and user-defined themes.
- Keyboard sounds and haptic feedback with independent controls.
- Keypress sound, vibration strength and animation preferences.
- One-handed, floating, split, compact and full-width modes.
- Toolbar ordering and shortcut visibility.
- Language order, layout selection and per-language settings.
- Import/export of settings through encrypted files.

Personalisation must not require accounts, online services or a premium upgrade.

## 9. Privacy and security controls

- Encrypted local personal data from the first implementation.
- Mandatory authenticated encryption for local persisted personal data.
- Mandatory end-to-end encryption for synced personal data.
- No plaintext keystroke, sentence or voice telemetry.
- Sensitive editor detection and no-learning mode.
- Respect the editor's no-personalised-learning signal.
- Explicit incognito session that discards in-memory context at session end.
- Clear personalisation, clipboard and cache controls.
- Device pairing, identity verification, device listing and revocation.
- Recovery workflow and key rotation.
- Permission minimisation and a published data inventory.

## 10. Companion and synchronisation

- Public product documentation and release notes.
- Pair and name devices without requiring personal identity fields.
- Show paired devices and last successful sync time.
- Revoke a device and rotate the synchronisation key.
- Show sync pause, conflict, unavailable and recovery states.
- Sync only selected supported settings, dictionaries, snippets and preferences.
- The relay stores opaque ciphertext with minimal delivery metadata.
- No remote typing history, raw messages, passwords, audio or clipboard history sync.
- React is outside the keyboard runtime; the keyboard works without it.

## 11. Accessibility and internationalisation

- TalkBack announcements for every key and toolbar control.
- Logical traversal order and stable focus.
- Switch Access and external keyboard compatibility.
- Large text and scaling that preserve usable touch targets.
- High contrast and colour-independent state cues.
- Reduced-motion behaviour and optional key animations.
- Right-to-left layouts and bidirectional text correctness.
- Locale-aware punctuation, numerals, date/decimal conventions and diacritics.
- Clear language names in their native scripts.
- Keyboard-only navigation for the companion portal.
- Voice and handwriting are enhancements, never the sole way to enter text.

## 12. Explicit non-features

KeelType will not add:

- Ads, paid tiers, premium unlocks, subscriptions or in-app purchases.
- Behavioural profiling, third-party analytics or typing telemetry.
- A cloud service that receives typed text to generate suggestions.
- Silent clipboard monitoring.
- Silent or background microphone capture.
- Forced account creation for local typing.
- Dark patterns that obstruct clearing data, disabling sync or revoking a device.

## 13. Feature completion checklist

A feature is accepted only when its positive path, lifecycle transitions, failure path, offline path, accessibility, sensitive-field behaviour, storage impact and security impact have been tested. Any external provider must have a documented data boundary and an explicit user action.
