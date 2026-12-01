# 0006. Use React for visual design without embedding it in the keyboard

- Status: Accepted
- Date: 2026-12-01
- Owners: Project maintainers

## Context

The visual system needs a fast way to prototype keyboard geometry, component states, motion, responsive form factors and settings flows. The production keyboard must remain native, low-latency, small and independent of browser runtimes.

## Decision

- Use React + TypeScript for a dedicated visual design workbench and the optional web companion.
- Keep shared colour, typography, spacing, key geometry and motion values in the versioned design source.
- Generate CSS variables and native Android resources from that single token source.
- Use synthetic sample text in the workbench; never connect it to a live editor or user clipboard.
- Implement production keyboard, onboarding and settings screens with native Kotlin/Android UI.
- Do not embed React Native, WebView, browser rendering or remote UI in the IME process.
- Keep optional Three.js/WebGPU experiments in the web workbench only; provide static fallbacks and reduced-motion behaviour.

## Alternatives

- A React Native keyboard runtime.
- A WebView-based keyboard surface.
- Separate, independently maintained token values for web and Android.
- Building every prototype directly in the Android app.

## Consequences

The workbench can iterate on design quickly without adding web runtime weight or a browser attack surface to the IME. Native components must implement the agreed design specification, with token parity validated during builds. Prototype visuals are not production proof; device testing remains necessary.

## Follow-up

Create the shared token schema and generator with the first real UI implementation. Add visual regression and native token-parity checks when both runtimes exist.
