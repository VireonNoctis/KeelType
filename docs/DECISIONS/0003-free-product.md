
# 0003. Keep KeelType free without monetisation

- Status: Accepted
- Date: 2026-12-01
- Owners: Project maintainers

## Context

The product is intended to provide a complete keyboard to all users without payment gates or advertising incentives that could conflict with privacy.

## Decision

KeelType has no subscriptions, paid tiers, premium features, paid unlocks, in-app purchases, advertisements, sponsored suggestions, behavioural profiling or sale of user data. Core and advanced keyboard capabilities are not monetised.

## Alternatives

- Free base version with paid premium features.
- Advertising-funded keyboard.
- Subscription for encrypted sync.

These alternatives conflict with the product direction.

## Consequences

Operating costs for any hosted relay or content distribution must be handled transparently by maintainers. Capacity and abuse limits may be required, but they must not turn into paid tiers or degrade local keyboard functionality. No promise of infinite cloud storage is implied.

## Follow-up

Before sync launch, publish service capacity, retention and any fair-use constraints without payment gates.
