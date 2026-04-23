# ADR 0006: Offline-First As A Product Reliability Rule

## Status

Accepted

## Context

Users should not lose core workflow capability just because the network is unstable. In BOOKS, local inventory work and synchronization awareness are part of the product experience, not optional enhancements.

## Decision

The app follows an `offline-first` strategy for data that is user-authored, operationally important, or required for continuity between sessions.

## Why Use Offline-First

- It protects the user workflow from temporary connectivity problems.
- It makes the app feel dependable even when backend communication is delayed.
- It prevents network timing from dominating the user experience.
- It creates room for retry-based sync without discarding local intent.

## Technique Used

- Persist local changes first when the flow demands continuity.
- Track whether local changes have already been synchronized.
- Let repository implementations decide when to read locally, send remotely, and reconcile outcomes.
- Reflect synchronization state in the UI so users can understand what happened.

## Where It Matters Most

- `Sell`: item management should not depend on an active connection.
- `Buy`: saved preferences should survive process death and offline usage.
- `Sync`: pending work must remain visible and retryable.

## Consequences

- The repository layer becomes more responsible because it must coordinate state transitions carefully.
- The user experience becomes more resilient and less fragile.
- The project accepts a little more state-management complexity in exchange for better reliability.
