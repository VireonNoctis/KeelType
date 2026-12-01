# Privacy and data inventory

- Status: product policy
- Last reviewed: 2026-12-01

## Core rule

KeelType processes ordinary typing on the device. It does not send raw keystrokes, surrounding text, submitted messages, passwords, clipboard values, audio recordings or voice transcripts to KeelType infrastructure.

Privacy controls apply to every feature, not only to a settings screen.

## Data inventory

| Data | Processing | Persistence | Network |
| --- | --- | --- | --- |
| Key events | In-memory input controller | Never | Never |
| Current composing text | In-memory; passed to the focused editor | Never by KeelType | Never |
| Bounded editor context | Local language engine only in eligible fields | Not retained as raw context | Never |
| Accepted-word statistics | Local personalisation | Encrypted local store | Only as part of explicitly enabled E2EE sync |
| Personal dictionary | Local language engine | Encrypted local store | Only encrypted when selected for sync |
| Snippets | Local shortcut engine | Encrypted local store | Only encrypted when selected for sync |
| Keyboard settings | Local configuration | Encrypted where personal or security-sensitive | Optional encrypted sync |
| Clipboard contents | Only after a user action | Encrypted, bounded history if enabled | Never |
| Voice audio | User-started on-device recognition | Never | Never to KeelType |
| Voice transcript | Inserted into the focused editor | Not retained by KeelType | Never |
| Handwriting strokes | Local recogniser | Never as raw strokes | Never |
| Language packs | Installed from a trusted distribution source | Local pack files | Download only on request |
| Sync envelope | Client-side encryption | Encrypted relay storage and local queue | Ciphertext only |
| Relay metadata | Delivery and abuse controls | Minimal operational retention | Necessary service traffic |
| Crash diagnostics | Content-free failure metadata | Limited and documented | Only after explicit diagnostic consent, if added |

## Defaults

- No account is required for local typing.
- No analytics, ad identifiers, tracking SDKs or behavioural profiling.
- No remote text inference.
- No network calls from the per-key input path.
- No microphone activation until the user presses the voice control.
- No clipboard polling or copying without user action.
- No automatic remote GIF or sticker search.
- No personal learning in sensitive fields.
- Encryption at rest is always on.
- Synchronisation may be unused; if enabled, encryption is always on.

## Optional network actions

A network request is permitted only for an explicit feature action or previously authorised device sync:

- Downloading a selected language or model pack.
- Searching a selected remote sticker or GIF provider using only the search query entered into that provider's search field.
- Pairing, synchronising or revoking devices.
- Fetching public documentation or release information from the companion.

The request must not include the current typed sentence, text around the cursor, message draft, contact list, host app identity or password-field data unless a narrowly documented platform contract makes a non-content identifier unavoidable. Any such metadata must be minimised and explained.

## Retention and deletion

- Raw key events and composing buffers are transient and discarded at session teardown.
- Local learning data is encrypted and removable through settings.
- Clipboard history has a bounded retention policy, user-visible expiration and clear-all action.
- Cached media and downloaded packs have separate cache and uninstall controls.
- The relay uses bounded retention and deletion semantics; exact values must be published before public sync launch.
- Device revocation stops future access and initiates key rotation.
- Users can export, clear or delete local personal data without needing a subscription.

## Diagnostics

Diagnostics are off by default unless a future, explicit consent flow is approved. A diagnostic bundle must be content-free, previewable and scrubbed before export. It must never contain key values, text, dictionary contents, clipboard data, audio, screenshots of typed content, secrets or recovery materials.

## Permissions

| Permission or capability | Policy |
| --- | --- |
| Bind input method | Required Android IME declaration. |
| Internet | Only for selected downloads, explicit provider queries and encrypted sync. |
| Microphone | Requested only when voice input is explicitly started. |
| Contacts | Not required. |
| Location | Not required. |
| Camera | Not required for ordinary typing; QR pairing should prefer supported system/companion flows and be assessed separately. |
| Broad file access | Not required. Use Android document picker for explicit import/export. |
| Notifications | Not required for typing; any sync status notification must be user-controlled. |

## Privacy test requirements

Use synthetic sentinel strings in automated tests. Verify that they do not occur in logs, crash payloads, network requests, relay storage metadata or diagnostics. Include tests for password fields, clipboard history, voice input, remote media search, sync and crash conditions.
