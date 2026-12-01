
# Project setup and implementation checklist

The repository currently contains the product specification and project tooling only. No Android, React or Kotlin server application has been created yet. Do not copy generic build commands into the documentation until the actual modules exist.

## Product and repository

- [x] Repository named KeelType.
- [x] Public description updated.
- [x] Free/no-ads/no-premium policy documented.
- [x] Product scope, privacy boundaries and feature catalogue established.
- [x] Android, companion and relay responsibilities separated.
- [ ] Choose and add a software licence.
- [ ] Publish supported Android versions and device matrix.
- [ ] Publish the project contact and private security reporting route.

## Android foundation

- [ ] Choose supported Android Gradle Plugin, Gradle wrapper, Kotlin and JDK versions using official compatibility matrices.
- [ ] Create a single Android app module initially.
- [ ] Register InputMethodService and settings activity.
- [ ] Define minimum and target Android SDK based on feature support and distribution requirements.
- [ ] Add native keyboard rendering, editor adapter and field policy.
- [ ] Add unit and instrumented test setup.
- [ ] Add a release size-reporting task.
- [ ] Document debug, release, install and device-test commands from the real Gradle tasks.

## Language assets

- [ ] Define versioned language-pack manifest and validation.
- [ ] Choose pack source and review language-data licences.
- [ ] Establish compressed and installed size budgets.
- [ ] Build first offline dictionary without a remote inference path.
- [ ] Add pack signature/hash verification and atomic install.
- [ ] Add Unicode, RTL and code-switching test data.

## Local security

- [ ] Choose encrypted local storage after reviewing schema and migration requirements.
- [ ] Design Keystore-backed key lifecycle.
- [ ] Implement authenticated encryption with unique nonces and schema binding.
- [ ] Test corruption, backup, restore, key invalidation and app-data deletion.
- [ ] Test that sensitive fields never contribute data.
- [ ] Verify logs, crash reports and diagnostics contain no typed content.
- [ ] Independently review security-sensitive implementation.

## Kotlin relay and synchronisation

- [ ] Choose a maintained, reviewed cryptographic protocol and implementation.
- [ ] Specify pairing, identity verification and device revocation.
- [ ] Implement ciphertext-only payload storage.
- [ ] Specify bounded metadata and retention.
- [ ] Implement replay protection, key epochs and conflict behaviour.
- [ ] Add recovery and lost-device tests.
- [ ] Obtain independent cryptographic review before public E2EE claims.

## React companion

- [ ] Create a separate React + TypeScript application only when pairing/device-management work begins.
- [ ] Select a package manager and commit the lockfile.
- [ ] Build responsive accessible documentation and device-management views.
- [ ] Ensure no typed content or decrypted local data is exposed to the web application.
- [ ] Add production build, browser tests, 404, metadata and accessibility checks.

## CI and release

- [x] Repository baseline configuration validator exists.
- [x] GitHub Actions checks action pinning and repository JSON.
- [ ] Add Gradle wrapper validation and Android build/test jobs after android/ exists.
- [ ] Add companion lint, typecheck, tests and build after web/ exists.
- [ ] Add relay tests and image/build checks after server/ exists.
- [ ] Pin every GitHub Action to a full commit SHA.
- [ ] Configure dependency review, secret scanning and push protection.
- [ ] Establish signed reproducible release artifacts.
- [ ] Add actual measured APK/AAB, language pack, latency, memory and battery reports.

## Repository security

- [ ] Enable private vulnerability reporting.
- [ ] Protect main and require relevant checks once they exist.
- [ ] Keep deployment credentials in a platform secret manager.
- [ ] Audit every permission and external dependency.
- [ ] Review language pack source, licence, provenance and integrity.
- [ ] Never commit local user data, real recovery keys or production secrets.

## Before the first implementation commit

- [ ] Re-read AGENTS.md, product specification and relevant ADRs.
- [ ] Choose toolchain versions and verify compatibility.
- [ ] Create only directories that immediately contain real project files.
- [ ] Add one runnable native input-method slice before broader features.
- [ ] Add tests before marking any feature implemented.
- [ ] Update architecture, setup and roadmap from the code that actually exists.
