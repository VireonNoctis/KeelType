
## Summary

Describe the user need and change. Do not include real text typed into other applications.

## Change type

- [ ] Feature
- [ ] Bug fix
- [ ] Refactor
- [ ] Documentation
- [ ] Build, tooling or CI
- [ ] Security / privacy

## Runtime and architecture

- [ ] Android Kotlin
- [ ] React companion
- [ ] Kotlin relay
- [ ] Language assets
- [ ] Cross-cutting documentation or tooling
- [ ] Runtime boundaries remain intact.
- [ ] No placeholder implementation or empty scaffolding was introduced.

## Privacy and security

- [ ] No raw typed content, passwords, clipboard values or voice data enters logs, network requests or diagnostics.
- [ ] Sensitive and unknown fields follow the restrictive policy.
- [ ] Local personal data remains encrypted at rest.
- [ ] Sync payloads remain end-to-end encrypted; no plaintext fallback exists.
- [ ] No unnecessary permissions, analytics, tracking, ads or payment code was added.
- [ ] Security implications and threat-model changes are documented.

## Performance and accessibility

- [ ] Per-key input has no network or blocking disk work.
- [ ] Storage, dependency, memory and latency impact were measured where applicable.
- [ ] Keyboard and screen-reader access remains usable.
- [ ] RTL, font scaling and reduced-motion behaviour were considered.
- [ ] Offline and partial-failure behaviour were checked.

## Validation

List the exact commands/checks run and their results.

- [ ] Relevant tests added or updated.
- [ ] Formatting, linting, type checks and builds run where configured.
- [ ] Documentation and ADRs updated where needed.
- [ ] Diff reviewed for secrets, generated artefacts and unrelated changes.

## Risk and rollout

Describe compatibility, data migrations, key/version changes, pack changes, operational risk and rollback steps. State all checks that were not run.
