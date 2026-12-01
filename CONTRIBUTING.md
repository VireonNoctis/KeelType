
# Contributing to KeelType

Contributions should improve a lightweight, local-first Android keyboard without weakening privacy, security, accessibility or the free product model.

## Start here

Read these documents before making a substantial change:

1. [Product specification](docs/PRODUCT_SPEC.md)
2. [Feature catalogue](docs/FEATURE_CATALOG.md)
3. [Architecture](docs/ARCHITECTURE.md)
4. [Security model](docs/SECURITY_MODEL.md)
5. [Privacy](docs/PRIVACY.md)
6. [Input pipeline](docs/INPUT_PIPELINE.md)
7. Relevant [architecture decision records](docs/DECISIONS/README.md)

Follow the repository-wide instructions in [AGENTS.md](AGENTS.md).

## Non-negotiable review criteria

- The Android keyboard remains native Kotlin. React stays in the separate companion.
- Basic typing works offline and without account creation.
- Local personal data is encrypted at rest; sync payloads are always end-to-end encrypted.
- No raw typed content, passwords, clipboard values, voice recordings or transcripts enter logs, analytics, crash reports, diagnostics or network requests.
- Sensitive and unknown editor fields do not contribute personalisation.
- No per-key network calls, synchronous I/O or large model work.
- No ads, subscriptions, paid tiers, premium features or data monetisation.
- Accessibility, RTL and low-memory device behaviour are part of feature acceptance.

## Development workflow

1. Check issues and pull requests for existing work.
2. Describe the user problem and intended behaviour.
3. Inspect the owning runtime and its boundaries before changing files.
4. Implement a focused, complete change with meaningful tests.
5. Update product, architecture, privacy or security documents when their contracts change.
6. Run the exact checks relevant to the files changed.
7. Review the diff for secrets, generated assets, content leakage and unrelated edits.

## Current repository checks

The repository is currently at specification stage. The available dependency-free repository validator is:

```bash
python3 scripts/validate.py
```

Android, web and relay build commands will be documented after those projects and their actual task names exist. Do not report unimplemented modules as tested.

## Security-sensitive contributions

Never use real text typed into other applications in fixtures, screenshots, logs or issue reports. Use synthetic data. Do not weaken field policy, encryption, key lifecycle or sync boundaries to make tests pass. Do not implement cryptographic primitives or protocols from scratch.

Potential vulnerabilities must be reported privately using [SECURITY.md](SECURITY.md), not in public issues.

## Pull requests

Include:

- Problem and expected behaviour.
- Changed runtime and files.
- Tests and exact results.
- Offline and failure-mode behaviour.
- Privacy and sensitive-field impact.
- Storage, memory, latency and battery impact where relevant.
- Documentation and migration changes.
- Any checks that could not be run.

Keep pull requests focused and reviewable. See [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).
