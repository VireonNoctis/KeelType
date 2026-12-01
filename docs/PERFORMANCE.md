
# Performance and storage budgets

- Status: initial engineering budgets; unmeasured
- Last reviewed: 2026-12-01

## 1. Product requirement

A keyboard is loaded in the context of another application and is used repeatedly throughout the day. It must feel immediate and must not compete unnecessarily for storage, RAM, CPU or battery.

Optimisation must be measured on physical devices and real release artefacts. A size target is not a verified result.

## 2. Initial storage budgets

| Measure | Initial target | Measurement rule |
| --- | ---: | --- |
| Base download | ≤ 8 MiB | Universal release download before optional packs; also report Play-delivered device split size where applicable. |
| Base installed size | ≤ 15 MiB | Installed app footprint on a clean supported device, including required native libraries and resources. |
| Individual language pack | Ideally ≤ 3 MiB | Compressed download; report installed size separately. |
| Optional model | Separate budget | Never bundle a large model in the base APK. Approve only after device-class benchmarks. |
| Cache | Bounded and user-clearable | Report maximum configured and observed cache sizes. |

These are initial aspiration budgets, not facts about an existing APK. Revisit them after a minimal native prototype, dictionary corpus selection and Play App Bundle analysis. Do not compromise text correctness, security or accessibility to hit a nominal number.

## 3. Build and packaging strategy

- Native Kotlin Android app; no React Native runtime, embedded browser or web bundle.
- R8 code shrinking and resource shrinking in release builds.
- Remove unused resources and dependencies.
- Deliver language data as independently installable packs.
- Use Android App Bundle delivery when appropriate so devices receive only needed native and resource splits.
- Avoid duplicate font, icon, image and model assets.
- Keep animation, sound and haptic resources optional and small.
- Inspect dependency graphs and APK/AAB contents on every release candidate.
- Track both compressed download and installed footprint; do not compare one against the other.

## 4. Runtime budgets to measure

| Area | Metric |
| --- | --- |
| Input view | Service-to-visible latency, cold and warm. |
| Key handling | Down-to-feedback and commit latency at p50, p95 and p99. |
| Suggestions | Candidate latency and cancellation rate by language pack. |
| Memory | Process PSS after idle, ordinary typing and extended sessions. |
| Startup | Application cold start and language-engine initialisation. |
| Battery | Active typing and idle keyboard energy on representative devices. |
| Storage | Base app, each pack, encrypted personal store and cache. |
| Network | Bytes and requests per explicit sync/download action; zero requests in local typing path. |
| Reliability | IME crashes, ANRs, stale-session operations and editor integration failures. |

Set numerical runtime SLOs only after representative devices and test methodology have been agreed. Report device, OS version, pack, thermal and test conditions with results.

## 5. Runtime rules

- No synchronous disk, network or model initialisation in the per-key path.
- No network calls from the keyboard's input event handler.
- Candidate work is asynchronous and cancelable.
- Use bounded caches and explicit pack limits.
- Release editor and session references when the session ends.
- Avoid repeated service creation or expensive view inflation where the platform lifecycle permits safe reuse.
- Do not keep microphone, camera, network polling or background work alive for typing.
- Background sync is bounded, user-controlled and deferrable.
- Large optional media assets are cached with a clear eviction path.

## 6. Release measurement

Every release candidate records build variant, commit, version, min/target SDK; universal and delivered APK/AAB sizes; installed base size on at least one baseline device; language pack compressed and installed sizes; memory and latency benchmarks; battery test conditions and observed impact; dependency count and largest added dependencies; network capture confirming that typing emits no requests; and regression against previous release values.

A size increase requires an identified dependency, asset or capability and an explicit reason. Do not silently relax the budgets.

## 7. Test device matrix

Include representative lower-memory and newer Android phones, a tablet/foldable class, multiple screen densities, low storage, API-level differences, physical keyboards, accessibility services and network conditions including airplane mode.

## 8. Failure policy

A slow or unavailable suggestion engine must not delay direct typing. An unavailable pack falls back to installed resources. A storage failure disables learning rather than writing plaintext. A sync failure never affects keyboard operation.
