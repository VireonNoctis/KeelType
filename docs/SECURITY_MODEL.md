# Security model

- Status: mandatory design constraints; cryptographic protocol selection remains subject to specialist review
- Last reviewed: 2026-12-01

## 1. Security objective

KeelType must prevent its own infrastructure and ordinary application components from collecting or exposing users' typed content. It must minimise persistent personal data, encrypt that data at rest and ensure every synchronised personal-data payload is end-to-end encrypted.

The Android keyboard is a highly trusted input surface. Treat its data access as a security boundary, not as ordinary application telemetry.

## 2. Protected assets

- Live text and composition buffers.
- Words around the cursor obtained from the host editor.
- Personal dictionary and learned word statistics.
- User snippets and shortcuts.
- Clipboard history.
- Language preferences and keyboard settings.
- Synchronisation keys, recovery material and device identities.
- Voice and handwriting input while being processed.
- Pairing tokens and encrypted backup envelopes.

## 3. Threat model

Consider accidental disclosure, malicious or compromised network infrastructure, compromised relay storage, malicious content providers, dependency compromise, local backups, logs, crash reporting, clipboard previews, stale editor sessions, device theft and unauthorised paired devices.

KeelType cannot protect text after it is committed into the destination application, protect a compromised operating system or device, or prevent a recipient application from transmitting the text it receives. These boundaries must be stated honestly.

## 4. Trust boundaries

### Host application and Android system

The keyboard receives editor metadata and may perform limited InputConnection operations. It must use only the current connection and only the bounded context required for a feature. It must never attempt to inspect arbitrary screen content or another application's private storage.

### KeelType process

Live input context is transient. Logs, exceptions, analytics and crash data must never include raw text, key values, surrounding content, clipboard contents, voice transcripts or recovery material.

### Local encrypted store

Personal dictionary items, word statistics, snippets, preferences that reveal personal details and clipboard history are encrypted before persistence. A storage failure must never trigger plaintext fallback.

### Network and relay

Transport uses TLS. Personal sync payloads are encrypted on the sending device and authenticated/decrypted only by authorised receiving devices. The relay has no decryption key. It may still observe IP addresses, request timing, envelope sizes and opaque identifiers; minimise and document this metadata.

### Third-party content providers

A provider receives only the explicit query necessary for the requested content. It must not receive the current editor text or inferred context. Provider integrations remain disabled unless selected by the user.

## 5. Mandatory encryption model

Encryption is always enabled and cannot be disabled in settings.

### At rest

- Keep long-lived key material in Android Keystore where supported.
- Use authenticated encryption from platform cryptography or a maintained, audited cryptographic library.
- Android's current cryptography guidance recommends AES-GCM for symmetric encryption; exact key sizes, key hierarchy and storage format require a reviewed implementation decision.
- Use unique nonces for each encryption operation as required by the selected primitive.
- Authenticate record type, schema version and ownership metadata as associated data where appropriate.
- Never store personal data in plaintext debug files, preferences, logs, database backups or exported diagnostics.
- Define device lock, backup, restore, reset and key-loss behaviour before implementation.

### In transit and end to end

- Use TLS for every network connection.
- Encrypt sync records on the originating device before transmission.
- The relay stores and forwards ciphertext only.
- The receiving device verifies integrity and authenticity before decrypting.
- Keys are provisioned through authenticated device pairing or user-controlled recovery, not through the relay.
- A server-side database, administrator or hosting provider must not be able to decrypt a sync payload.

### Cryptographic implementation gate

Do not invent a cipher, key exchange, nonce scheme, password KDF, key rotation mechanism or recovery protocol. Before coding sync, select a maintained, independently reviewed implementation; document supported algorithms, Android compatibility, key lifecycle, rollback protection and recovery. Obtain an independent cryptographic review before public claims of complete end-to-end security.

## 6. Sensitive-field policy

At minimum, disable personalisation, learning, suggestions that inspect surrounding text, clipboard history, snippet matching, voice transcription, handwriting context persistence and sync contributions for password fields and other sensitive editor states.

Respect Android's editor flags, including the no-personalised-learning signal. Detection must be based on EditorInfo input types and privacy flags, not guessed from application names. Unknown or contradictory metadata fails closed for learning.

## 7. Key lifecycle

The implementation must define:

- First-install key creation.
- Key storage and usage restrictions.
- Device-unlock and optional biometric gating for management operations.
- Pairing and adding a device.
- Removing or revoking a device.
- Key rotation after revocation or suspected compromise.
- Recovery-code creation and validation.
- Device migration and backup restore.
- App-data clearing and uninstall consequences.
- Corrupt or unavailable key handling.

Keystore-backed keys may be hardware-backed on supported devices, but hardware security availability varies. The UI and documentation must not claim StrongBox or hardware backing on every device.

## 8. Logging and diagnostics

Allowed diagnostics are operational and non-content-bearing: component state, bounded error codes, elapsed time, API level and non-sensitive build metadata. Do not log key events, key characters, text fragments, dictionary candidates, clipboard values, audio, recovery codes or key material.

Tests must scan logs and captured network payloads for sentinel strings to prove that typed test content does not escape.

## 9. Permissions

Basic typing must not request microphone, contacts, location, camera or broad storage access. Request the microphone only for a user-started voice session. Internet access exists solely for explicitly enabled sync, language-pack downloads and explicit remote content lookup; the keyboard must still work when those services are unreachable.

## 10. Security release gates

- Threat model reviewed before persistent user data is implemented.
- Sensitive-field tests pass on real editor types.
- Encrypted store has corruption, migration and key-loss tests.
- No plaintext persistence or network payloads.
- Pairing and revocation tests cover replay, wrong-device, expired-code and lost-device cases.
- Dependencies and pack sources have licence and vulnerability review.
- Release artefacts are reproducible and signed.
- Independent review of the synchronisation protocol is complete before public E2EE claims.
- Public security reporting route is enabled and monitored.

## 11. Security limitations

KeelType cannot make a compromised device trustworthy, protect text after the destination app receives it, or stop screenshots, screen readers, accessibility services or the destination application from accessing their intended content. Android may expose limited editor context by design. These limitations are not reasons to weaken KeelType's own boundaries; they are part of an honest threat model.

## References

- [Android Keystore system](https://developer.android.com/privacy-and-security/keystore)
- [Android cryptography guidance](https://developer.android.com/privacy-and-security/cryptography)
- [Android IME guide](https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method)
