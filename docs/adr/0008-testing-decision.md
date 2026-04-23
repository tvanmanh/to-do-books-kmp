# ADR 0008: Testing Decision And Coverage Strategy

## Status

Accepted

## Context

BOOKS is a modular KMP application with clear boundaries between domain, data, presentation, shared platform services, and app bootstrap. The product also relies on offline-first state, mocked remote APIs, local persistence, and background synchronization. That combination means regressions can appear in more than one place:

- business rules can fail before data is saved
- repositories can drift out of sync with local and remote state
- Room queries can break pending or synced behavior
- ViewModels can expose incorrect UI state even when lower layers are correct
- UI flows can still regress after lower-layer tests pass

Because the project is layered, the testing strategy should also be layered. The goal is not to test every class the same way. The goal is to test each module where it introduces risk, behavior, or coordination.

## Decision

BOOKS uses a multi-layer testing strategy with most confidence coming from fast tests below the UI layer and a smaller number of Android UI tests for high-signal flows.

### Primary Testing Rule

Test behavior at the lowest layer that owns the decision.

Examples:

- validate sell-book input in the use case test, not only in UI tests
- verify pending or synced transitions in repository and database tests, not only on screen
- verify screen state mapping and user actions in ViewModel tests
- use UI tests for critical journeys, not for every business rule permutation

## Testing Scope By Layer

### Domain: Use Cases

Use case tests cover:

- input validation
- business rules
- orchestration between domain objects and repositories
- error or success decisions before the presentation layer sees them

Use case tests should stay lightweight and fast. They are usually pure unit tests with fake repositories or controlled collaborators.

What to test here:

- valid and invalid sell-book submissions
- field normalization or transformation
- business constraints before persistence
- use-case result decisions when repository input changes

What not to push here:

- Room behavior
- Retrofit details
- Compose rendering

### Data: Repository

Repository tests cover:

- local and remote coordination
- offline-first behavior
- pending-to-synced transitions
- mapping between data models and domain models
- conflict handling and sync cleanup behavior

Repositories are one of the highest-risk layers in BOOKS because they decide how local storage, remote state, sync metadata, and domain contracts stay aligned.

What to test here:

- wishlist changes reflected in catalog and detail flows
- sell listing persistence and sync status changes
- manual sync success and failure handling
- pagination and filtering behavior exposed to the domain layer
- fallback behavior when network is unavailable

### Data: Database

Database tests cover:

- DAO queries
- entity insert, update, delete behavior
- observable table updates
- pending and synced flag transitions
- local state integrity for offline-first features

Room tests matter because the project depends on local truth to support wishlist, sell listing, and sync behavior even when the network is unavailable.

What to test here:

- `WishlistEntity` read and write behavior
- `SellBookEntity` pending flag changes
- `SyncStateEntity` last-sync and status persistence
- DAO queries used by repository flows

### Data: Network

Network tests cover:

- remote data source behavior
- DTO parsing and mapping
- mocked interceptor contracts
- request parameters that affect paging, sorting, or filtering
- timeout or failure translation where the network layer owns it

Because BOOKS currently uses a mocked API contract, these tests are still important. They protect the expected shape of the backend layer and keep fake transport behavior honest.

What to test here:

- mock response contract stays stable
- paging metadata is parsed correctly
- sorting and filtering inputs reach the data source correctly
- remote models convert into the expected domain-facing structures

### Presentation: ViewModel

ViewModel tests cover:

- initial state
- loading, success, empty, and error state transitions
- event handling
- search, filter, sort, and pagination behavior
- button enablement and user feedback state

This is the layer where use-case output becomes screen behavior, so ViewModel tests should verify the contract between the domain and the UI.

What to test here:

- call screen paging and filter state
- buy wishlist tab behavior
- sell create-listing flow
- sync button enable or disable logic
- offline message and retry state changes

### UI: Instrumentation / Compose UI

UI tests cover:

- critical entry points
- navigation to major flows
- visible regression-prone states
- interaction wiring for important actions

UI tests should be selective. They are slower and more brittle than lower-layer tests, so they should confirm important user journeys rather than carry all coverage alone.

What to test here:

- app launches and navigates to major feature flows
- critical screen actions render the expected state
- high-visibility regressions in Home, Call, Buy, Sell, and Sync

## Libraries Used

The current testing stack in BOOKS is intentionally small and conventional.

| Library | Purpose |
| ------ | ------- |
| `kotlin.test` | Multiplatform-friendly assertions for shared tests |
| `JUnit 4` | JVM and Android unit test runner support |
| `kotlinx-coroutines-test` | Deterministic coroutine scheduling and async control |
| `Turbine` | `Flow` testing and stream assertions |
| `MockK` | Mocking collaborators where a fake is not the better fit |
| `androidx.room:room-testing` | Room-specific database test support |
| `androidx.test.ext:junit` | Android instrumentation test integration |
| `Espresso` | Android instrumentation helpers where needed |
| `Compose UI Test` | Compose semantics-based UI assertions and interactions |

## Techniques Used

### 1. Fake Collaborators First

Prefer fake repositories, fake data sources, or controlled in-memory data when the objective is to validate business behavior. Fakes are easier to reason about and usually describe the architecture better than heavy mocks.

### 2. Mock Only At Boundaries

Use mocking when a collaborator is expensive, awkward, or irrelevant to the behavior under test. Good examples are callback-style collaborators or narrow interaction-verification cases.

### 3. Deterministic Coroutine Control

Use test dispatchers and coroutine test schedulers so asynchronous logic runs predictably and without timing flakiness.

### 4. Flow Assertions

Use `Turbine` or explicit collection helpers to verify observable state changes, paging streams, and sync state emissions.

### 5. Real DAO Verification

When persistence behavior matters, prefer real Room-backed DAO tests over mocking SQL behavior. This keeps local-state regressions visible early.

### 6. Narrow UI Assertions

In Compose UI tests, assert user-visible semantics and key interactions instead of implementation details such as exact tree shape or internal state.

### 7. Error And Retry Verification

Where a screen or repository supports retry, test:

- initial failure state
- retry action dispatch
- recovery to success
- no stale error state after recovery

## Recommended Test Distribution

```mermaid
flowchart TD
    A["Use Case Tests"] --> B["Repository Tests"]
    B --> C["Database And Network Tests"]
    C --> D["ViewModel Tests"]
    D --> E["Selective UI Tests"]
```

Interpretation:

- most quantity should live in use case, repository, and ViewModel tests
- database and network tests protect technical contracts
- UI tests should stay smaller and high value

## Coverage Guidance By Module

| Module | Main Focus | Preferred Test Style |
| ------ | ---------- | -------------------- |
| `:domain` | Business rules and use-case decisions | Shared unit tests |
| `:data:repository` | Coordination, mapping, sync behavior | Unit tests with fakes |
| `:data:database` | DAO correctness and persisted state | Room-backed tests |
| `:data:network` | DTO parsing and transport contract | Unit tests with mocked transport |
| `:presentation:*` | Screen state and event handling | ViewModel unit tests |
| `:app` / integration surface | Navigation and critical UX regression checks | Android instrumentation / Compose UI tests |

## Existing Test Examples In This Codebase

Current tests already reflect the intended direction:

- `domain/src/commonTest/.../SaveSellBookUseCaseTest.kt`
- `data/network/src/test/.../BooksRemoteDataSourceTest.kt`
- `data/database/src/androidTest/.../BooksDaoTest.kt`
- `data/repository/src/test/.../SellRepositoryImplTest.kt`
- `presentation/sell/src/commonTest/.../SellViewModelTest.kt`
- `app/src/androidTest/.../BooksUiTest.kt`

These files are not the full target state, but they represent the expected testing shape across layers.

## Why This Strategy Fits BOOKS

- It protects the highest-risk parts of the app: offline state, sync transitions, pagination, and wishlist consistency.
- It keeps most verification fast by pushing coverage below the UI.
- It matches the modular architecture, because each layer can be tested close to its own responsibility.
- It reduces coupling between test suites and implementation details.

## Consequences

- More behavior is verified near the source of truth instead of only through screens.
- Repository and ViewModel tests become first-class citizens in the codebase.
- UI tests stay useful, but they do not become the only confidence mechanism.
- Test maintenance becomes more predictable because each suite has a clear purpose.
