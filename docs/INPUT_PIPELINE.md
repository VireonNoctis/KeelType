# Input pipeline and session lifecycle

- Status: target behaviour with an initial native direct-input implementation
- Last reviewed: 2026-12-20

## Overview

![KeelType typing lifecycle](../assets/keeltype-input-lifecycle.svg)

KeelType must distinguish the editor's declared purpose before enabling suggestions, learning, history or auxiliary input. Every text-changing operation belongs to the active IME session and current InputConnection.

## Implemented Phase 2 slice

The Android app now registers KeelTypeImeService as a platform input method. It classifies each incoming EditorInfo, renders a native keyboard surface and sends tap input to the current editor connection. The current surface includes QWERTY and symbols, shift, space, backspace, editor actions and specialised numeric, phone, email and URI key layouts.

This is direct tap input only. Candidate generation, autocorrect, dictionaries, personalisation, clipboard, gestures and optional input modes are not active. The current build does not save or transmit typed text and has no network permission.

The field policy only permits transient surrounding-text access for known ordinary text fields without the no-personalised-learning flag. That access is currently used only to calculate grapheme-safe backspace. Passwords, unknown editors and specialised fields use the platform delete-key path and never request surrounding text. The personalisation permission in the policy is a future gate; no learning or personal-data persistence is implemented.


## 1. Android IME lifecycle

The native service extends Android InputMethodService. Its important lifecycle boundaries are:

1. Service creation and view preparation.
2. onStartInput receives EditorInfo and begins an editor session.
3. Field policy classifies inputType, imeOptions and privacy flags.
4. onStartInputView presents the appropriate keyboard surface.
5. Key and gesture events are translated into input actions.
6. InputConnection performs composing, commit, deletion and cursor operations.
7. onFinishInputView hides the surface; onFinishInput closes the editor session.
8. Session-scoped context and transient buffers are discarded.

Lifecycle callbacks can occur more than once as focus and visibility change. The implementation must not assume a one-to-one relationship between service creation and a single typing session.

## 2. Field classification

The field policy evaluates the available EditorInfo metadata before any language feature reads surrounding text.

| Editor class | Keyboard behaviour |
| --- | --- |
| General text | Full language engine and permitted local personalisation. |
| Person/name | Name-friendly suggestions and conservative correction. |
| Email | Email-oriented keys and domain shortcuts; no ordinary prose correction. |
| URI / URL | URL symbols, slash, dot and domain-friendly candidates. |
| Search | Search action key and relevant punctuation. |
| Numeric | Number layout; no ordinary word prediction. |
| Phone | Telephone layout and dialling symbols. |
| Date / time | Numeric and date-oriented controls. |
| Password / web password / visible password | Secure layout; no learning, suggestions, history, clipboard retention or sync. |
| No personalised learning flag | Disable personalised learning even when ordinary suggestions are permitted by the editor. |
| Unknown or inconsistent metadata | Choose the conservative mode and do not persist context. |

Password and sensitive field detection must account for Android input variations and editor-provided privacy flags. A field that cannot be classified safely must not contribute to learning.

## 3. Event processing

### Tap input

1. Hit testing resolves a key using measured bounds.
2. The input controller resolves shift, symbol, repeat and alternate-key state.
3. The event becomes a character or editing command.
4. The controller applies editor-specific behaviour.
5. Text is composed or committed through the current InputConnection.
6. Candidate refresh runs asynchronously and cannot delay the committed character.

### Composing text and autocorrect

- Use composing text while a word is still being edited.
- Keep the composing region bounded to the current token or explicitly selected replacement.
- Display candidate alternatives without replacing text unexpectedly.
- Commit a candidate only after user selection or a clearly configured autocorrect rule.
- Keep correction undo available and preserve cursor position.
- Finish composition at separators, editor actions and session transitions.

### Deletion and cursor actions

- Backspace removes one appropriate grapheme cluster, not one UTF-16 code unit.
- Word deletion uses locale-aware boundaries and never crosses the current selection unexpectedly.
- Cursor movement uses the live editor connection; stale offsets are not reused after external edits.
- Selection and replacement operations are bounded and use current editor state.
- Unsupported editor operations degrade to direct character entry rather than corrupting text.

### Prediction

The engine receives only the amount of surrounding context needed for a candidate. It runs locally, uses installed language assets and produces ranked candidates. It must never send context to a server. Candidate generation is asynchronous and cancellation-aware when the session changes.

## 4. Swipe typing

1. Pointer down begins a gesture on a key.
2. Motion is sampled and mapped to key-centre coordinates.
3. The recogniser resolves the path against the active language pack.
4. Candidate words are scored using local dictionaries and sequence data.
5. The user selects a candidate or the configured top candidate is committed.
6. The recogniser discards its temporary trace after completion or cancellation.

Gesture recognition must distinguish ordinary taps, multi-touch, keyboard resizing, scrolling and stylus input. It must not prevent a user from typing each key individually.

## 5. Personalisation

Personalisation is local. It may retain minimal word-level statistics such as accepted-word frequency, user-added vocabulary and explicit corrections. It must not save full sentences, message bodies, form values or password content.

Only eligible general-text sessions contribute. The data is encrypted before persistence. Users can pause learning, inspect and remove dictionary items, reset all personalisation or run an incognito session.

## 6. Clipboard

Clipboard operations are user-initiated. The keyboard may show the current clipboard after the user opens the clipboard surface. Persistent history is separately controlled, encrypted and bounded by retention rules. Sensitive clipboard items are excluded. KeelType must honour Android clipboard privacy behaviour and sensitivity metadata.

## 7. Voice input

- The user explicitly starts voice input.
- The microphone state is visible and has a stop/cancel action.
- Prefer Android on-device speech recognition only when the device reports that it is available for the selected locale.
- KeelType must not silently switch to a network recogniser.
- Audio is transient and is not retained by KeelType.
- When offline recognition is unavailable, the UI explains that voice input is unavailable while normal keyboard input remains available.

## 8. Handwriting

Stylus input is detected as a separate input mode. Handwriting recognition uses supported Android handwriting APIs or an explicitly installed local recogniser. Android 14+ handwriting capabilities are checked at runtime; unsupported devices retain tap and swipe typing.

## 9. Session teardown and failure

At finish or cancellation:

- Discard transient typed context and gesture paths.
- Cancel outstanding candidate work.
- Clear references to the previous InputConnection and editor metadata.
- Stop microphone capture if active.
- Do not persist partial compositions or error payloads.
- Do not run delayed callbacks against a later editor session.

If the editor connection becomes invalid, stop modifying text, refresh the session state and allow ordinary user recovery. Never retry a destructive text operation against an unknown cursor.

## 10. Required tests

- Every supported inputType class and password variation.
- Editor-provided no-learning flag.
- Lifecycle changes during composition and suggestions.
- Focus changes between two different editors.
- Editor recreation, orientation changes and process death.
- Unicode combining marks, emoji sequences, surrogate pairs and grapheme deletion.
- Null or restricted surrounding-text results.
- Rapid key events while suggestions are still computing.
- InputConnection failure and host app behaviour differences.
- Airplane mode and missing language packs.
- Clipboard sensitivity and explicit user activation.
- Microphone permission denial and unavailable on-device recognition.

## Platform references

- [Create an input method](https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method)
- [InputMethodService lifecycle](https://developer.android.com/reference/android/inputmethodservice/InputMethodService)
- [Stylus input in text fields](https://developer.android.com/develop/ui/views/touch-and-input/stylus-input/stylus-input-in-text-fields)
- [SpeechRecognizer](https://developer.android.com/reference/android/speech/SpeechRecognizer)
- [Secure clipboard handling](https://developer.android.com/privacy-and-security/risks/secure-clipboard-handling)
