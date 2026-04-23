# ADR 0002: Modular Clean Architecture As The Default Project Shape

## Status

Accepted

## Context

BOOKS contains several feature flows with different interaction patterns, persistence rules, and synchronization needs. If these concerns lived in one large module, the code would become harder to test, harder to navigate, and easier to couple by accident.

## Decision

The project uses a modular clean-architecture structure with explicit feature and layer boundaries.

### Clean Architecture Diagram

```mermaid
flowchart TD
    subgraph PRESENTATION["Presentation"]
        VIEW["View / Screen"]
        VM["ViewModel"]
        VIEW --> VM
    end

    subgraph DOMAIN["Domain"]
        UC["UseCase"]
        RC["Repository Contract"]
        VM --> UC
        UC --> RC
    end

    subgraph DATA["Data"]
        RI["Repository Implementation"]
        LOCAL["Local Data Source"]
        REMOTE["Remote Data Source"]
        RC --> RI
        RI --> LOCAL
        RI --> REMOTE
    end
```

## Why This Shape Fits BOOKS

- It keeps domain rules insulated from UI and infrastructure churn.
- It prevents presentation modules from depending directly on network or database implementation details.
- It reduces the blast radius of feature work because changes tend to stay inside one module boundary.
- It gives the team a place for reusable widgets and shared contracts without turning them into a dumping ground.
- It aligns with the KMP direction because the inner layers are already designed to be less platform-bound.

## Why This Is The Right Choice For This Project

Architecture should match the actual shape of the product and team. In BOOKS, modular clean architecture is not being used as a generic best practice; it is being used because the project characteristics justify the extra structure.

### 1. Project Size

BOOKS is no longer a single-screen or prototype-style application. It already contains multiple feature areas with separate responsibilities:

- dashboard-style overview
- remote listing and filtering
- local-first CRUD
- synchronization workflows
- shared UI and cross-feature state

For a project of this size, a flat or tightly coupled structure would become difficult to maintain quickly. Modularization creates clearer ownership and reduces the chance that a small feature change spills across unrelated areas.

### 2. Feature Complexity

The app mixes several kinds of technical behavior:

- remote data fetching
- local persistence
- background synchronization
- derived UI state
- offline-first reconciliation

That combination is a strong signal that responsibilities should be split. Clean architecture helps separate business rules from transport, storage, and rendering concerns, which is especially useful when one feature touches both local and remote data.

### 3. Team Skill And Working Style

This approach assumes a team that is already comfortable with Kotlin, Android architecture patterns, and explicit separation of concerns. For this team profile, modular clean architecture is a productivity tool rather than unnecessary overhead.

It fits well when the team wants:

- constructor-driven design
- testable use cases
- explicit contracts
- feature-level ownership
- low ambiguity around dependency direction

If the team were much less experienced, a lighter structure might be easier at the beginning. But for a senior or growing Android team, this architecture gives long-term clarity and reduces rework.

### 4. Scalability

BOOKS is designed to grow. New features, additional use cases, richer sync logic, or future platform-sharing work should be possible without rewriting the entire structure.

The modular setup helps scalability by:

- making new feature modules easier to add
- keeping shared code in deliberate locations
- preventing direct coupling between features
- allowing infrastructure code to evolve independently from UI code

This does not only mean user growth or app size growth. It also means codebase growth, team growth, and maintenance growth.

### 5. Platform Direction

Because the project is Kotlin-first and shaped with KMP in mind, the architecture needs inner layers that are less platform-dependent. Clean architecture supports that well because domain and coordination logic can stay closer to platform-neutral code, while UI and Android-specific integrations remain at the outer layers.

This makes the architecture a practical platform decision, not only an organizational one.

### 6. Delivery Duration And Product Lifetime

For a short-lived demo, full modular clean architecture might be more structure than necessary. BOOKS, however, is documented and organized as a maintainable product codebase, not as a throwaway sample.

That changes the decision:

- short-term speed still matters
- medium-term maintainability matters more
- long-term extensibility cannot be ignored

This architecture is a deliberate tradeoff. It accepts a bit more upfront structure in exchange for better stability over the lifetime of the project.

## Decision Summary

Modular clean architecture is appropriate for BOOKS because the project already has enough size, enough technical variation, and enough long-term intent to justify stronger boundaries. The team skill level and Kotlin/KMP direction also make this architecture a natural fit rather than an artificial pattern choice.

## Folder Structure

```text
BOOKS/
├── app/
├── composeApp/
├── data/
│   ├── database/
│   ├── network/
│   └── repository/
├── di/
├── domain/
├── navigation/
├── presentation/
│   ├── home/
│   ├── call/
│   ├── buy/
│   ├── sell/
│   └── sync/
├── shared/
└── docs/
    ├── adr/
    └── sequences/
```

## Layer Responsibilities In Practice

| Layer             | Responsibility                                                                     |
| ----------------- | ---------------------------------------------------------------------------------- |
| `presentation:*`  | Owns screen state, user actions, routes into a feature, and feature-specific UI    |
| `domain`          | Defines the language of the business: models, contracts, and use cases             |
| `data:repository` | Translates use-case requests into coordinated local and remote work                |
| `data:network`    | Holds transport concerns such as API contracts, DTOs, and remote access logic      |
| `data:database`   | Owns local persistence, entities, DAO contracts, and Room-backed storage           |
| `di`              | Assembles the runtime graph without leaking wiring concerns into features          |
| `shared`          | Contains reusable widgets, wrappers, and project-wide helpers with broad ownership |

## Data Flow

```mermaid
flowchart LR
    UI["UI / Screen"] --> VM["ViewModel"]
    VM --> UC["Use Case"]
    UC --> RC["Repository Contract"]
    RC --> RI["Repository Implementation"]
    RI --> LOCAL["Local Data Source / Room"]
    RI --> REMOTE["Remote Data Source / Retrofit"]
    LOCAL --> RI
    REMOTE --> RI
    RI --> VM
    VM --> UI
```

## Consequences

- The structure is more verbose than a single-module app, but that extra ceremony buys clarity.
- Teams can review feature work with cleaner ownership and fewer hidden dependencies.
- New contributors need to learn the boundaries first, but once they do, the project becomes easier to navigate.
