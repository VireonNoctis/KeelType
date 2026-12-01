
# 0005. Keep language intelligence on-device

- Status: Accepted
- Date: 2026-12-01
- Owners: Project maintainers

## Context

Prediction, correction, swipe recognition and personalisation operate on highly sensitive text. Remote inference would require sending editor content away from the device and create a dependency in the typing path.

## Decision

- Run baseline language processing locally.
- Do not expose a network interface from the language engine.
- Do not send text around the cursor, compositions, typed sentences or password data to KeelType services.
- Keep optional models as downloadable local packs and exclude them from the base installation.
- No cloud fallback when local voice recognition or an optional model is unavailable.
- Do not persist raw sentences or message bodies for personalisation.

## Alternatives

- Server-side prediction and correction.
- Hybrid cloud fallback when the device is offline or unsupported.
- Bundling a large generative model.

These alternatives create privacy, network and storage costs that do not meet the product requirements.

## Consequences

Language pack quality, supported locales and model capability vary by device and installed assets. The baseline engine must still provide useful typing. Missing assets must never block text input.

## Follow-up

Evaluate dictionary formats, pack licensing and on-device algorithms before selecting a specific implementation or model.
