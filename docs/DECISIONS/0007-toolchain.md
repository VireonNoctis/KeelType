# 0007. Pin the Phase 1 toolchain

- Status: Accepted
- Date: 2026-12-01
- Owners: Project maintainers

## Context

Phase 1 introduces independently built Android and web surfaces. Tool versions must be explicit, mutually compatible and reviewable. The Android target must support API 37 while retaining API 26 as the minimum runtime.

## Decision

- Android Gradle Plugin 9.6.0 with Gradle 9.9.1 and JDK 17.
- Use AGP's built-in Kotlin integration rather than adding a second Kotlin Android plugin.
- Android compile SDK and target SDK 37; minimum SDK 26.
- React 19.2.0 and TypeScript 5.9.3 with Vite 8.4.0, `@vitejs/plugin-react` 6.3.0 and Node.js 24.
- Pin direct npm dependency versions exactly; commit the generated npm lockfile before treating web builds as reproducible.
- The Gradle wrapper scripts/JAR must be generated and committed before treating Android builds as reproducible.
- Recheck upstream compatibility and security advisories during dependency updates.

## Consequences

The selected Android plugin supports API 37 and requires at least Gradle 9.9.1; the project pins the current supported Gradle 9.9.1 and JDK 17. The current repository includes wrapper distribution configuration but not the generated wrapper executable/JAR. The web project pins direct dependencies but does not yet commit a package lock. Both build entry points are configured, but reproducible CI build gates remain open until those lock artifacts are committed and the builds pass.

## References

- [Android Gradle Plugin 9.6.0 release notes](https://developer.android.com/build/releases/agp-9-6-0-release-notes)
- [Kotlin built-in integration](https://developer.android.com/build/migrate-to-built-in-kotlin)
- [Vite 8 documentation](https://vite.dev/guide/)
