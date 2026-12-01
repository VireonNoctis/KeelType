
# Encrypted synchronisation

- Status: target protocol requirements; cryptographic suite and wire format pending review
- Last reviewed: 2026-12-01

## 1. Purpose and defaults

Synchronisation lets a user move selected personal settings between devices without giving KeelType infrastructure access to the underlying data.

Sync is a user-controlled capability. It may remain unused indefinitely; the keyboard, local encryption and local personalisation do not depend on it. If sync is enabled, encryption is mandatory and cannot be disabled or bypassed.

The product must never synchronise raw keystrokes, sentence history, passwords, current editor context, clipboard history, voice recordings or transcripts.

## 2. Data eligible for sync

The user may choose supported categories such as keyboard layout and appearance preferences, installed-language preferences, personal dictionary entries, user-created snippets and shortcuts, and eligible word-level learning signals where a privacy review establishes a clear user benefit.

Excluded categories include raw sentences, messages, drafts, passwords, credentials, authentication tokens, current editor context, clipboard contents and history, voice recordings and transcripts, handwriting strokes, crash logs, analytics and data from password or incognito sessions.

Every category must have an explicit schema and version. Adding a category requires a privacy review and a decision record.

## 3. Actors and trust

| Actor | Trust and responsibility |
| --- | --- |
| Existing device | Holds the current user-authorised data and creates encrypted sync envelopes. |
| New device | Establishes its identity, proves pairing approval and decrypts only after key provisioning. |
| Pairing channel | Short-lived authenticated exchange used to verify devices and establish cryptographic material. |
| Relay | Untrusted transport and ciphertext storage. It never receives decryption keys. |
| User recovery material | A user-controlled means of authorising a replacement device when no existing device is available. |

The relay is not trusted with content confidentiality. TLS protects transport; end-to-end cryptography protects content from the relay and its operators.

## 4. Pairing journey

1. The user explicitly starts pairing on an already authorised device.
2. The existing device creates a short-lived pairing request and a high-entropy ephemeral secret.
3. The new device scans or enters the pairing payload through a deliberate user action.
4. Both devices display a matching verification value or equivalent authenticated confirmation.
5. The user confirms that the devices are the intended pair.
6. The devices establish an authenticated key exchange and provision the required sync key material directly to the new device.
7. The new device requests ciphertext envelopes from the relay and decrypts locally.
8. Both devices record the authorised device relationship and key version.

The QR payload must expire quickly, be single-use and contain no plaintext personal data. Do not rely on an unauthenticated QR code as proof of device identity.

## 5. Relay contract

The relay may store opaque ciphertext envelope bytes, opaque account and device identifiers, protocol and schema versions, monotonic sequence metadata for ordering and replay detection, and bounded creation, expiry and delivery metadata.

The relay must not store plaintext dictionaries, snippets, settings or personalisation records; private keys, sync secrets, recovery phrases or key-encryption keys; raw editor text, key values, clipboard records, voice data or transcripts; or plaintext device labels that reveal personal details.

Envelope sizes and timing may still reveal activity patterns. Minimise metadata, avoid stable identifiers in unnecessary places, apply quotas and publish retention limits before launch.

## 6. Envelope requirements

A sync envelope must be authenticated and versioned. Its protocol must define a reviewed cipher suite and key derivation/exchange protocol; unique nonce generation; authenticated associated data for protocol version, record category, device identity and sequence; replay, reorder, duplicate and downgrade protection; maximum payload sizes and decompression limits; schema validation after decryption; safe handling of malformed envelopes; key versioning and rotation; expiry and deletion semantics.

The implementation must use a maintained, independently reviewed cryptographic library. Do not invent a protocol or implement primitives directly. The accepted suite and implementation must be recorded in a later ADR after compatibility and security review.

## 7. Conflict and merge behaviour

- Settings use explicit versioned last-writer or field-level merge rules.
- Dictionary entries use stable IDs and conflict-safe add/update/delete metadata.
- Concurrent edits must not silently overwrite a user's latest intentional change.
- Tombstones are encrypted and retained only as long as needed for convergence.
- Unsupported schemas are quarantined; they are not interpreted as a known version.
- Sync errors never corrupt local typing data or prevent keyboard use.
- The user can inspect conflicts and choose a resolution when automatic merging is unsafe.

## 8. Device revocation

When a device is revoked, the relay stops issuing new envelopes to it, remaining devices create a new key epoch, future envelopes use the new epoch, and local UI records the result. Previously available ciphertext may remain accessible to a device that already copied it; revocation cannot retroactively erase data from a device outside the user's control. The UI must explain this limitation.

## 9. Recovery

Recovery must not require the relay to know a master secret. The eventual design may use a user-held high-entropy recovery code, an authorised existing device or another reviewed mechanism.

Recovery material is generated locally and shown only during an explicit flow. KeelType does not email or upload it. Recovery attempts are rate-limited without exposing whether a secret is correct. The user must be told the consequence of losing recovery material. Recovery is tested across device loss, reinstall, OS restore, key invalidation and relay outage. No hidden support override can decrypt user data.

## 10. Failure and offline behaviour

Sync may queue ciphertext locally while offline. Typing, suggestions and installed local features continue without relay access. Retries are idempotent and bounded. Invalid authentication or malformed envelopes are rejected without plaintext fallback. A failed sync does not discard local data. The user sees the last confirmed sync state, not a fabricated success indicator. Users can pause, resume, revoke devices and clear local queued envelopes.

## 11. Security and acceptance tests

- Pairing QR expiry, reuse and wrong-device verification.
- Man-in-the-middle and key-substitution attempts.
- Replay, reordering, truncation and duplicate envelope delivery.
- Tampering with ciphertext, nonce, associated data and version fields.
- Revocation, key rotation and old-key rejection.
- Lost device and recovery flows.
- Relay database inspection proves only ciphertext and bounded metadata exist.
- Sentinel personal data does not appear in request bodies, relay logs or error output.
- Offline queueing, retry and conflict resolution.
- Upgrade and downgrade compatibility.
- Device clock skew and expired envelope handling.

## 12. Release gate

Do not publish an end-to-end encryption claim until the exact protocol, key lifecycle, recovery, relay storage, metadata exposure and implementation have been independently reviewed. A passing unit test suite alone is not a cryptographic audit.
