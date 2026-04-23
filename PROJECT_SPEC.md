# PROJECT_SPEC

## 1. Execution Brief

You will receive a `PROJECT_SPEC.md`.

Your role:

- You are a senior mobile developer with 10+ years of experience.

Your job:

- Implement the project or task based on the specification.
- Follow the documentation strictly.
- If the request is to build a full project, create the project from scratch in the current workspace.
- Do not improvise a different architecture unless the spec explicitly allows it.
- If implementation reveals a practical gap, refine the spec carefully and keep the final project aligned with the improved version.

This document is intended to work as an implementation contract, not only as a product note.

## 2. Purpose

This file defines the final reusable standards for a Kotlin Multiplatform mobile project similar to `BOOKS`.

It should be used as:

- a project blueprint
- an architecture contract
- a naming and folder guide
- a delivery checklist
- a lessons-learned reference for future projects

## 3. Project Goal

Build a real Kotlin Multiplatform mobile app for both:

- Android
- iOS

The project must not stop at Android-first architecture. Shared business logic, shared presentation modules, and reusable UI should be implemented in KMP modules, while platform wrappers stay thin.

## 4. Core Product Flows

The default project shape includes:

- `Home`
- `Call`
- `Buy`
- `Sell`
- `Sync`

These flow names can change in another project, but the architecture pattern should remain the same.

## 5. Final Module Structure

```text
:app                     -> Android entry point only
:composeApp              -> app bootstrap and root container

:data:network            -> API, DTOs, remote datasource, adapters, interceptor
:data:database           -> Room database, dao, entity, datasource, migration
:data:repository         -> repository implementations, coordination, retry, sync logic

:domain                  -> repository contracts, use cases, model/data, model/domain, adapters

:di                      -> dependency registration and platform wiring
:navigation              -> routes and navigation graph

:presentation:home       -> screen, viewmodel, state, feature components
:presentation:call       -> screen, viewmodel, state, feature components
:presentation:buy        -> screen, viewmodel, state, feature components
:presentation:sell       -> screen, viewmodel, state, feature components
:presentation:sync       -> screen, viewmodel, state, feature components

:shared                  -> constants, utils, bridge, resources, reusable widgets

:iosApp                  -> iOS wrapper, app entry, managers, assets
```

## 6. Dependency Rules

Allowed:

- `presentation -> domain, navigation, shared`
- `data -> domain, shared`
- `composeApp -> navigation, di, presentation, shared`
- `app -> composeApp, di, shared`
- `di -> all modules for wiring only`

Forbidden:

- `domain -> data`
- `domain -> Android framework`
- `presentation -> data`
- `presentation -> API or DAO`
- direct feature-to-feature dependency
- duplicated model or repository logic across layers

## 7. Shared Module Rules

Recommended `shared` layout:

```text
shared/
  constants/
  utils/
  bridge/
    formatter/
    network/
    notifications/
    sync/
    time/
  rsc/
    assets/
    color/
    strings/
  widgets/
```

Rules:

- `utils/` is for helper wrappers and extension functions such as `Resource` and `rememberNetworkStatus()`
- `bridge/` is for `expect/actual` contracts and platform bridge implementations
- `rsc/strings/StringsApp` is the central place for shared user-facing copy
- avoid scattering constants, strings, and bridge contracts across unrelated packages

## 8. Model Rules

`domain/model` must contain two subfolders:

- `domain/model/data`
- `domain/model/domain`

Rules:

- repository contracts return data-facing models
- use cases convert data models into domain models
- adapters live in `domain/adapter`
- domain-facing models should use the `Domain` suffix

## 9. Network Rules

Recommended network structure:

```text
data/network/
  api/
  datasource/
    adapter/
  interceptor/
  model/
  NetworkModule.kt
```

Rules:

- repositories depend on a remote datasource interface, not its implementation
- DTO-to-data conversion belongs in datasource adapter files
- base URLs and shared constants belong in `shared/constants`

## 10. Database Rules

Recommended database structure:

```text
data/database/
  BooksDatabase.kt
  dao/
  entity/
  datasource/
    adapter/
  migration/
```

Rules:

- each entity must have its own DAO
- each DAO must have its own local datasource interface and implementation
- avoid one giant DAO and one giant local datasource
- prepare migration structure in advance

Migration setup must support:

- `exportSchema = true`
- manual migrations
- auto migration template support

## 11. UI Composition Rules

Use direct screen entry points:

- `HomeScreen`
- `CallScreen`
- `BuyScreen`
- `BuyDetailScreen`
- `SellScreen`
- `SyncScreen`

Rules:

- small screen-specific sections stay in the screen file
- only move meaningful heavy pieces into `ui/component/`
- if a component file becomes large, split it internally before creating more files
- do not keep unnecessary `*Route` wrappers
- ViewModels must expose read-only state only

## 12. Offline, Sync, and Error Rules

The project should support:

- offline-first local persistence where appropriate
- real pending/synced state
- manual sync
- background sync
- visible last sync time
- network-aware UI
- retry and timeout behavior
- clear error-state mapping

Rules:

- never fake sync success while offline
- do not advance last sync time on blocked or failed sync
- keep pending counts consistent across screens
- block unsafe network actions when offline
- keep offline-safe local actions available

## 13. iOS Wrapper Rules

Keep the iOS wrapper thin and grouped:

```text
iosApp/iosApp/
  App/
  Managers/
  Assets.xcassets/
```

Rules:

- use the CocoaPods workspace when pods are integrated
- keep native managers outside the app root when they grow
- configure app icons and launch screen explicitly
- prefer clean native setup over UI-layer visual workarounds

## 14. Testing Rules

Required coverage areas:

- use cases
- repositories
- remote datasource
- database/dao
- ViewModels
- selective UI/instrumentation flows

Rules:

- test behavior at the layer that owns the decision
- keep most coverage below the UI layer
- use meaningful scenario-based tests, not placeholder tests
- document important test intent with short comments where helpful

## 15. Documentation Rules

The project should include:

- `README.md`
- ADRs
- feature sequence diagrams
- `PROJECT_SPEC.md`

`README` should stay practical and concise.

ADRs should explain why decisions were made.

Sequence diagrams should reflect the current architecture, not earlier intermediate structures.

## 16. Lessons Learned

Important lessons from this project:

- do not keep parallel Android-only and KMP runtime UI paths
- keep `composeApp` bootstrap-only
- organize shared bridge, utils, strings, and resources early
- prepare migration and iOS native grouping early
- avoid both huge files and over-fragmented tiny files
- continuously verify builds after structural refactors
- correctness of behavior matters as much as architectural purity

## 17. Delivery Checklist

Before calling the project complete, verify:

- Android and iOS both run
- shared modules are actually used by both platforms
- module boundaries match the spec
- bridges are grouped under `shared/bridge`
- helper wrappers are under `shared/utils`
- network and database layers use interface-first datasource structure
- use cases perform model conversion
- screens are readable and not over-fragmented
- sync/offline behavior is honest and consistent
- tests are meaningful
- docs are updated to the final architecture

