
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

## Android security

- [Android Keystore system](https://developer.android.com/privacy-and-security/keystore) — non-exportable key storage and key-use restrictions.
- [Android cryptography guidance](https://developer.android.com/privacy-and-security/cryptography) — platform crypto recommendations and deprecated APIs.
- [Android security best practices](https://developer.android.com/privacy-and-security/security-best-practices) — application-level security practices.

## Diagram design

- [Diagram Design repository](https://github.com/cathrynlavery/diagram-design) — reference for editorial architecture and workflow diagram design.
- [Diagram Design skill](https://github.com/cathrynlavery/diagram-design/blob/main/skills/diagram-design/SKILL.md) — visual selection, SVG primitives, accessible diagrams and layout guidance.

## Implementation verification

The selected APIs, SDK versions, language-pack formats, cryptographic protocol and libraries must be re-verified against their official documentation at the time implementation starts. A reference link is not proof that a dependency has been selected or that an implementation has been reviewed.
