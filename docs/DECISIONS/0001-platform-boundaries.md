
# 0001. Keep input native and companion services separate

- Status: Accepted
- Date: 2026-12-01
- Owners: Project maintainers

## Context

The keyboard is activated inside arbitrary Android applications and must render and commit text with minimal latency, memory use and attack surface. Management and device-pairing interfaces have different runtime requirements and must not access typed text.

## Decision

- Implement the keyboard and settings application natively in Kotlin on Android.
- Use Android InputMethodService and InputConnection for the system input lifecycle.
- Keep React + TypeScript in a separate companion web application.
- Use Kotlin for the optional ciphertext relay service.
- Keep the relay and companion outside the keyboard's per-key input path.
- Do not embed React Native or WebView in the Android keyboard.

## Alternatives

- A single React Native mobile application.
- A WebView-based keyboard UI.
- A shared multi-runtime framework across Android, web and server.

## Consequences

The Android app remains small and platform-native. Some UI and data contracts are duplicated across Kotlin and TypeScript boundaries and must be versioned deliberately. The web companion is not required for local typing.

## Follow-up

Choose exact SDK and framework versions when implementation begins. Keep runtime boundaries explicit in CI and dependency reviews.
