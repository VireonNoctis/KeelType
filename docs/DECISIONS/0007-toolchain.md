# 0007. Pin the Phase 1 toolchain

- Status: Accepted
- Date: 2026-12-01
- Owners: Project maintainers

## Context

Phase 1 introduces independently built Android and web surfaces. Tool versions must be explicit, mutually compatible and reviewable. The Android target must support API 37 while retaining API 26 as the minimum runtime.

## Decision

- Android Gradle Plugin 9.5.0 with Gradle 9.9.1 and JDK 17.
- Use AGP's built-in Kotlin integration rather than adding a second Kotlin Android plugin.
- Android compile SDK and target SDK 37; minimum SDK 26.
- React 19.2.0 and TypeScript 5.9.3 with Vite 8.4.0, `@vitejs/plugin-react` 6.3.0 and Node.js 24.
- Tailwind CSS 4.3.5 and `@tailwindcss/vite` 4.3.5 are the only web styling system.
- Three.js 0.187.0 is a lazy-loaded workbench-only visual dependency, never an Android dependency.
- Direct npm dependency versions are exact; the generated `web/package-lock.json` is committed.
- Gradle wrapper scripts/JAR and distribution checksum are committed and verified in CI.
- Recheck upstream compatibility and security advisories during dependency updates.

## Consequences

The project commits the npm package lock and Gradle wrapper scripts/JAR with a pinned distribution checksum. CI verifies `npm ci`, the TypeScript check, the React production build and Android debug assembly. API 37 remains the configured target; CI must move to API 37 when its stable SDK catalogue supports it.

## References

- [Android Gradle Plugin 9.6.0 release notes](https://developer.android.com/build/releases/agp-9-5-0-release-notes)
- [Kotlin built-in integration](https://developer.android.com/build/migrate-to-built-in-kotlin)
- [Vite 8 documentation](https://vite.dev/guide/)
