
# Language engine

- Status: target design
- Last reviewed: 2026-12-01

## 1. Goals

The language engine improves local typing while remaining fast, predictable, multilingual and small enough for a lightweight keyboard.

It is a local component. It does not expose a network API and cannot send text to the relay, companion or third-party language provider.

## 2. Engine stages

1. **Input normalisation:** handle Unicode safely and identify grapheme, word and script boundaries.
2. **Tokenisation:** segment the current composing token and the minimal context needed for suggestions.
3. **Candidate retrieval:** query compact wordlists, frequency data and user dictionary.
4. **Candidate scoring:** combine lexical frequency, local context, edit distance, script and language selection.
5. **Policy filtering:** remove unsafe, inappropriate or field-incompatible candidates and apply editor policy.
6. **Presentation:** rank candidates and return promptly; direct typing must not wait for this stage.
7. **Learning:** update only minimal word-level signals in eligible fields, then persist them through encrypted storage.

The engine accepts an explicit immutable context object with a bounded text window, active locale and field policy. It must not reach into the global editor, InputConnection or Android UI.

## 3. Baseline algorithm

Start with a small deterministic engine before evaluating neural models:

- Compact locale-aware dictionaries.
- Prefix and approximate lookup.
- Word frequency and simple n-gram or equivalent local context scores.
- Conservative autocorrection with a reliable undo path.
- User-managed personal dictionary.
- Language-specific casing, punctuation and tokenisation.
- Cache of recent candidate lookups with a strict memory limit.
- Cancellation of stale work when the composition or editor changes.

A candidate must not replace the current composition merely because its score is highest. The user controls candidate selection, and aggressive correction remains configurable.

## 4. Multilingual behaviour

- Maintain explicit installed locales and user-selected active languages.
- Detect script and language candidates locally from a bounded token.
- Support code-switching without forcing every token into one active language.
- Preserve diacritics, combining marks, right-to-left scripts and locale-specific punctuation.
- Make language switching available through a keyboard control and optional gesture.
- Use locale-aware sorting and display native language names.
- Do not infer identity or sensitive traits from the selected language.

## 5. Swipe decoding

The swipe recogniser receives a temporary path of key-centre samples and the active layout geometry. It retrieves likely words from a compact lexicon, scores path similarity and local word frequency, then returns candidates.

The path is discarded when the gesture ends. It is not retained as behavioural telemetry. A swipe recogniser must not be required for ordinary tap typing and must not prevent text entry when its worker is busy.

## 6. Dictionary pack format

A language pack should be independently versioned and installable. Its manifest records stable pack identifier and locale; pack schema version and minimum compatible engine version; compressed and uncompressed size; cryptographic hash and signing or trusted-distribution metadata; source provenance and licence; dictionary, frequency and segmentation asset names; optional model requirements and hardware notes; and update and retirement policy.

Reject oversized, malformed, unsigned where signing is required, mismatched-hash or incompatible packs. Installation is atomic; a failed upgrade keeps the previous valid pack.

Pack files contain language resources, not user data. Personal dictionary entries and learning signals remain in the encrypted personal store.

## 7. Optional machine-learning features

Neural autocorrect, advanced grammar, style transformations or handwriting recognition may be evaluated only after the baseline engine is useful.

Each model is downloaded separately and installed only after user selection; evaluated for licence, provenance, supply-chain and security issues; benchmarked for RAM, storage, startup cost, inference latency and battery; run locally with a documented execution boundary; versioned with a safe fallback to the baseline engine; excluded from sensitive fields; and removable without losing core typing functionality.

No generative model is bundled in the base application. A model must not introduce cloud fallback or collect telemetry.

## 8. Corrections and safety

- Do not automatically modify URLs, email addresses, code-like strings, identifiers or numeric values using prose rules.
- Keep a visible correction undo path.
- Respect the editor's no-learning flag.
- Unknown field policy disables personal learning.
- Do not retain raw sentences or message bodies for personalisation.
- Candidate generation and correction errors must never block text commit.

## 9. Performance constraints

Candidate results are produced asynchronously and cancellation-aware. Candidate generation cannot block the UI thread. Dictionary lookup must be bounded and predictable. Memory caches have explicit size limits and eviction. Pack parsing is validated off the UI thread. No per-keystroke network, disk scan or large model initialisation. Pack-size budgets are in [Performance budgets](PERFORMANCE.md).

## 10. Tests

Cover locale segmentation, Unicode grapheme boundaries, diacritics, RTL, code-switching, correction undo, URLs/emails/code, field-policy isolation, pack corruption, upgrade rollback, cache bounds, stale-work cancellation, deterministic scoring and offline operation.
