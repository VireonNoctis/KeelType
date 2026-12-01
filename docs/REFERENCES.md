
# Technical references

- Research check: 2026-12-01
- Preference: primary documentation and maintained upstream sources over secondary summaries.

## Android input method

- [Create an input method](https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method) — service declaration, lifecycle, IME UI, InputConnection, composing text and input subtypes.
- [InputMethodService API](https://developer.android.com/reference/android/inputmethodservice/InputMethodService) — lifecycle callbacks and service contract.
- [EditorInfo API](https://developer.android.com/reference/android/view/inputmethod/EditorInfo) — field metadata and editor flags.
- [InputConnection API](https://developer.android.com/reference/android/view/inputmethod/InputConnection) — editor interaction and composing operations.
- [Stylus input in text fields](https://developer.android.com/develop/ui/views/touch-and-input/stylus-input/stylus-input-in-text-fields) — handwriting and stylus behaviour.
- [Custom text editors](https://developer.android.com/develop/ui/views/touch-and-input/stylus-input/custom-text-editors) — Android 14+ handwriting integration and capability checks.
- [SpeechRecognizer API](https://developer.android.com/reference/android/speech/SpeechRecognizer) — on-device recognition availability and explicit recogniser creation.
- [Secure clipboard handling](https://developer.android.com/privacy-and-security/risks/secure-clipboard-handling) — clipboard privacy and sensitive content handling.
- [Copy and paste](https://developer.android.com/develop/ui/views/touch-and-input/copy-paste) — user-visible clipboard operations and sensitive-content metadata.

## Public keyboard capability references

These official product guides were checked on 2026-12-01 to construct the feature inventory. Availability varies by device, OS version, locale and installed language support; KeelType's own availability is determined by runtime capability checks.

- [Keyboard setup](https://support.google.com/gboard/answer/6380730) — install, settings, languages and enabling input options.
- [Keyboard use and language switching](https://support.google.com/gboard/answer/2842292) — layouts, emoji/GIF entry, cursor movement and handwriting entry.
- [Suggestions and correction](https://support.google.com/gboard/answer/7068415) — suggestions, corrections and dictionary actions.
- [Glide typing](https://support.google.com/gboard/answer/2811346) — continuous path typing.
- [Clipboard smart paste](https://support.google.com/gboard/answer/10742542) — pinned clips and extracting useful parts of copied blocks.
- [Theme, sound and vibration](https://support.google.com/gboard/answer/6102154) — themes, key sounds, vibration and emoji sizing.
- [Inline search and sharing](https://support.google.com/gboard/answer/9058099) — explicit keyboard search and insertion of a result.
- [Translate while typing](https://support.google.com/gboard/answer/7421372) — source/target language selection and preview before insertion.
- [Advanced voice typing](https://support.google.com/gboard/answer/11197787) — punctuation, language detection, voice commands and correction workflows on supported devices.
- [Expanded voice dictation](https://support.google.com/gboard) — current Rambler voice-input topic; natural speech cleanup and device-specific availability.
- [Device-specific expanded writing tools](https://support.google.com/gboard/answer/17470061) — additional suggested-writing styles on supported hardware.
- [Sign-to-text](https://support.google.com/gboard) — current sign-language-to-text help topic and its language/device limitations.
- [Proofreading](https://support.google.com/gboard/answer/14164531) — proofreading and explicit correction/undo.
- [Writing tools](https://support.google.com/gboard/answer/16515540) — proofread, rephrase, tone, shorten, elaborate and emoji suggestions.
- [Morse input](https://support.google.com/gboard/answer/9011881) — alternate two-key input and Switch Access.
- [Keyboard feature index](https://support.google.com/gboard) — current help categories and device-specific capabilities.
- [Android keyboard listing](https://play.google.com/store/apps/details?id=com.google.android.inputmethod.latin) — published feature summary and supported-language examples.

The public feature list changes. Re-check the relevant guide, model requirements and licensing constraints before implementation. Do not copy external branding, proprietary artwork or source assets.

## Android security

- [Android Keystore system](https://developer.android.com/privacy-and-security/keystore) — non-exportable key storage and key-use restrictions.
- [Android cryptography guidance](https://developer.android.com/privacy-and-security/cryptography) — platform crypto recommendations and deprecated APIs.
- [Android security best practices](https://developer.android.com/privacy-and-security/security-best-practices) — application-level security practices.

## Diagram design

- [Diagram Design repository](https://github.com/cathrynlavery/diagram-design) — reference for editorial architecture and workflow diagram design.
- [Diagram Design skill](https://github.com/cathrynlavery/diagram-design/blob/main/skills/diagram-design/SKILL.md) — visual selection, SVG primitives, accessible diagrams and layout guidance.

## Implementation verification

The selected APIs, SDK versions, language-pack formats, cryptographic protocol and libraries must be re-verified against their official documentation at the time implementation starts. A reference link is not proof that a dependency has been selected or that an implementation has been reviewed.
