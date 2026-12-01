
# 0002. Make encryption a mandatory product invariant

- Status: Accepted policy; protocol details pending specialist review
- Date: 2026-12-01
- Owners: Project maintainers

## Context

Personal dictionaries, snippets, preferences, learning signals and selected sync records can reveal user habits or private information. Encryption must not become a paid, optional or user-disableable feature.

## Decision

- Personal data persisted by KeelType is encrypted at rest by default.
- All personal-data payloads synchronised between devices are encrypted end-to-end before leaving the sender.
- The relay never receives decryption keys or plaintext sync records.
- Encryption is not a toggle and cannot be disabled.
- Sync itself may remain unused; ordinary typing never depends on sync.
- Raw typed text, messages, passwords, clipboard history and voice recordings are never sync categories.

This decision accepts the security policy, not a specific cipher suite or wire protocol. Those remain pending an independent design review.

## Alternatives

- Encryption only for paid users.
- Optional local encryption.
- TLS-only server-side encryption.
- Server-held keys and server-side decryption.

These alternatives do not satisfy the product's privacy commitments.

## Consequences

Key lifecycle, pairing, revocation, recovery, migration and data loss must be designed before persistence and sync become production capabilities. Key invalidation or storage failure must fail closed; plaintext fallback is prohibited.

## Follow-up

Select a maintained, independently reviewed implementation. Document metadata visibility and obtain independent cryptographic review before public E2EE claims.
