# Architecture decision records

This directory records decisions that affect more than one component, are costly to reverse or establish a security/product invariant.

## Index

| ADR | Status | Decision |
| --- | --- | --- |
| [0001](0001-platform-boundaries.md) | Accepted | Native Android keyboard; separate React companion and Kotlin relay. |
| [0002](0002-mandatory-encryption.md) | Accepted policy; crypto details pending review | Encryption at rest always on; sync always E2EE. |
| [0003](0003-free-product.md) | Accepted | No paid tiers, ads, subscriptions or data monetisation. |
| [0004](0004-small-footprint.md) | Accepted | Lightweight native base app with modular language packs. |
| [0005](0005-local-first-language-engine.md) | Accepted | Typing intelligence runs locally and never sends editor content to a server. |
| [0006](0006-visual-workbench.md) | Accepted | React powers the visual design workbench; production keyboard UI remains native. |
| [0007](0007-toolchain.md) | Accepted | Pin the Phase 1 Android and web toolchain. |
| [0008](0008-web-visual-stack.md) | Accepted | Tailwind CSS is the only web styling system; Three.js is isolated to workbench previews. |

## Record format

Each record contains status, date, context, decision, alternatives, consequences and follow-up constraints. Update the index whenever an ADR is added, superseded or deprecated.

Use Proposed when the trade-off still needs user or specialist approval. Do not convert an implementation assumption into an accepted decision without evidence.
