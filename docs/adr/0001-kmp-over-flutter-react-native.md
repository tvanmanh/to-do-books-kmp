# ADR 0001: Choosing Kotlin Multiplatform As The Strategic Direction

## Status

Accepted

## Context

BOOKS is being built by a Kotlin-oriented mobile team and is intended to run on both Android and iOS from one shared codebase. The architecture therefore needs to support shared business rules, shared presentation modules, reusable UI, and platform-specific integration without drifting into two separate application structures.

The main options considered for long-term direction were:

- `Kotlin Multiplatform`
- `Flutter`
- `React Native`

## Decision

The project adopts `Kotlin Multiplatform (KMP)` as the long-term direction for shared code.

The implementation adopts Kotlin Multiplatform as the real project foundation, not only as a future option. Shared business logic, presentation modules, and reusable UI live in KMP modules, while the platform wrappers stay focused on native integration.

## Why Not Flutter

- It introduces a separate rendering model and a different application stack from the team’s native Android toolchain.
- It would move the center of gravity away from Kotlin and Jetpack, which are already the team’s strongest working assets.
- Native platform integration would still be possible, but it would no longer be the natural default path for the project.

## Why Not React Native

- It adds a JavaScript-centered runtime to a project that is otherwise designed around Kotlin.
- Core rules and state coordination would drift away from the language used by the Android implementation.
- Platform-sensitive behavior would become harder to reason about because ownership is split across different runtimes and ecosystems.

## Why KMP

- The shared code can stay in Kotlin, which keeps the development model consistent.
- Native UI can still be built with platform-specific tools where that gives the best result.
- The clean-architecture boundaries already used by the project map naturally to shared and platform-specific code.
- It supports shared business logic and shared Compose Multiplatform presentation while still leaving room for platform-native integration where needed.
- It protects long-term optionality without forcing the codebase into two parallel implementations.

## Consequences

- The project stays Kotlin-first while supporting both Android and iOS in one architecture.
- Shared modules need stronger discipline around platform independence and package ownership.
- Cross-platform support becomes part of the implementation model, not a later migration project.
