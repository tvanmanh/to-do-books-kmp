# ADR 0004: Shared Ktor Client For The Network Boundary

## Status

Accepted

## Context

The project depends on remote operations for the `Call`, `Buy`, and `Sync` flows. The network boundary needs to be explicit, coroutine-friendly, shared across Android and iOS, and easy to keep deterministic while the app still uses mocked responses.

## Decision

The network layer uses a shared `Ktor Client` implementation in `commonMain`.

## Why Ktor Client

- One network implementation can be shared by both Android and iOS.
- API contracts stay interface-driven and easy to review.
- Coroutine support fits naturally with the rest of the project.
- Ktor `MockEngine` keeps mock responses deterministic without splitting platform behavior.
- Transport models remain clearly separated from domain models.

## Why This Works Well Here

- The current app behavior is intentionally deterministic, and Ktor `MockEngine` works well for that setup.
- Repositories can depend on a dedicated remote data source interface instead of low-level request code.
- Remote transport models can stay isolated behind datasource adapters instead of leaking into the domain layer.
- The network module stays replaceable if mocked endpoints later become real services.
- Both apps now use the same mock backend store and request path, which keeps behavior consistent across platforms.

## Consequences

- Network logic remains local to `data:network`.
- The project preserves a clean handoff point between transport data and business data.
- Moving toward production endpoints later should require less structural change.
- Platform DI only needs to provide platform-specific services; the actual HTTP client flow is shared.
