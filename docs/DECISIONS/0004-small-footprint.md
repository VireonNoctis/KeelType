
# 0004. Keep the base installation lightweight

- Status: Accepted
- Date: 2026-12-01
- Owners: Project maintainers

## Context

A keyboard is a frequently loaded system component. Large runtimes, bundled models and oversized media can increase installation size, memory use and startup cost.

## Decision

- Use native Kotlin and Android APIs for the keyboard.
- Do not embed web runtimes in the input method.
- Keep the base app limited to essentials and a small baseline language engine.
- Ship language dictionaries and optional models as versioned modular packs.
- Use shrinking, resource optimisation and measured dependency budgets.
- Establish initial storage targets and measure actual release artefacts.

## Alternatives

- Bundle all language data and neural models in one large installation.
- Load keyboard UI from a web application.
- Use a large cross-platform runtime for the system keyboard.

## Consequences

Users may install optional language packs separately. The app must explain pack sizes and preserve existing typing when optional assets are missing or unavailable.

## Follow-up

Validate the initial budgets against a working release build and adjust only with measured evidence. Keep security and accessibility ahead of nominal size.
