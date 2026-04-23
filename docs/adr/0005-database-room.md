# ADR 0005: Room As The Local Persistence Layer

## Status

Accepted

## Context

BOOKS needs dependable local storage for saved wishlist entries, sell inventory records, and synchronization metadata. The persistence choice must be structured, predictable, and comfortable for long-lived Android maintenance.

## Decision

The local database layer uses `Room`.

## Why Room

- It is a mature choice in the Android ecosystem.
- DAO-based access keeps read and write paths explicit instead of hidden behind generic storage utilities.
- It works well with coroutines and observable streams.
- Query validation at compile time reduces a class of persistence mistakes.
- It fits the existing split between local data source, repository, and domain contracts.

## Why This Matters Here

- The `Sell` flow must continue to work without immediate network availability.
- The `Buy` flow benefits from lightweight local preference-style persistence for saved items.
- The `Sync` flow needs durable status tracking across app restarts.

## Structure Decision

The database layer is intentionally split into:

- one `BooksDatabase`
- per-entity DAO files
- per-entity local datasource contracts and implementations
- datasource adapter files where entity-to-data conversion is needed
- migration support prepared for both manual and auto-migration paths

This avoids a single oversized DAO or datasource becoming the hidden center of the persistence layer.

## Consequences

- Local storage concerns stay contained inside `data:database`.
- The project gets a reliable foundation for offline-first behavior.
- Schema changes will require deliberate migration handling, which is an acceptable tradeoff for stronger structure.
- Future schema changes are easier to introduce because migration structure and schema export are prepared in advance.
