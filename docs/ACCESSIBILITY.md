
# Accessibility and internationalisation

- Status: product requirements
- Last reviewed: 2026-12-01

## 1. Principle

The keyboard is a primary input surface. Accessibility is a core capability and must be designed into key geometry, semantics, focus, language behaviour and settings rather than added after the visual design.

## 2. Screen readers

- Every key exposes a stable accessible name and role.
- Shift, caps lock, symbol layer, language, candidate and toolbar states are announced.
- Candidate changes are announced without interrupting every character entry.
- TalkBack focus follows a predictable order and does not jump when suggestions refresh.
- Key descriptions include alternate characters when they are relevant.
- Decorative key previews are not announced.
- Voice, handwriting and gesture controls expose a clear status and an accessible cancellation action.
- Do not announce typed characters in a way that leaks sensitive input beyond the platform's intended accessibility behaviour.

## 3. Motor and touch access

- Touch targets remain comfortably sized at supported display scales.
- Adjacent keys have enough separation to reduce accidental activation.
- All essential actions have a non-gesture alternative.
- Swipe typing can be disabled independently from tap typing.
- Key repeat, long-press delay, haptic intensity and gesture sensitivity are configurable.
- One-handed and floating layouts respect safe screen bounds.
- Switch Access and external input methods can navigate keyboard controls.

## 4. Visual access

- Light and dark themes meet appropriate contrast requirements.
- High contrast and clear key borders are available.
- State never depends on colour alone.
- Key labels remain legible under font scaling and display-size changes.
- Keypress animations respect reduced-motion preferences.
- Haptics and sounds are optional and independently configurable.
- The companion uses semantic HTML, logical heading order, visible focus and accessible forms.

## 5. Language and direction

- Support right-to-left scripts and bidirectional text.
- Mirror layout where appropriate without reversing language-specific symbol ordering incorrectly.
- Preserve combining marks, grapheme clusters, emoji sequences and diacritics.
- Use locale-aware punctuation, numerals and word boundaries.
- Display language names in their native forms where possible.
- Support per-language dictionaries and layouts without requiring a network connection after installation.

## 6. Voice and handwriting

Voice and handwriting are optional input modes, not requirements for using the keyboard. Voice is user-started, visibly active and cancellable; speech recognition and speech cleanup must run on-device, with no silent cloud fallback. Spoken commands must expose a visible state and a touch alternative. Handwriting has clear recognition feedback and a way to correct or discard a result. Morse input and any sign-to-text mode are capability-gated, explicitly activated and have touch/keyboard alternatives. Camera use for sign-to-text is visible and stops immediately when the user exits. None of these modes replaces ordinary tap input.

## 7. Companion accessibility

- Keyboard navigation and visible focus across all controls.
- Screen-reader labels for pairing status, device lists and errors.
- QR pairing has a manual alternative.
- Device revocation requires a clear confirmation and reports the outcome.
- Reduced motion is respected.
- Errors explain what happened and how to recover.
- No essential feature depends on colour perception, hover or animation.

## 8. Verification

Test on physical devices with TalkBack, Switch Access, display scaling, high contrast, reduced motion, external keyboard, RTL locales and one-handed use. Companion tests include keyboard-only navigation, screen-reader use and narrow viewport layouts.
