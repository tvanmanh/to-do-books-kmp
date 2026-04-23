# BOOKS

## Project Overview

BOOKS is a Kotlin Multiplatform mobile application that supports both Android and iOS from one shared codebase. The project uses modular clean architecture, shared Compose Multiplatform UI, reusable design components, and an offline-first data approach so product flows can stay consistent across platforms while still allowing platform-specific integration where needed.

The application currently focuses on five main product flows:

- `Home` for entry navigation and high-level state visibility
- `Call` for contact browsing, filtering, and simulated call actions
- `Buy` for catalog discovery, detail viewing, and wishlist management
- `Sell` for local listing creation and inventory management
- `Sync` for manual sync feedback and background sync status

## Demo Videos

- Android demo: [docs/demo/Demo_Android.mp4](docs/demo/Demo_Android.mp4)
- iOS demo: [docs/demo/Demo_iOS.mp4](docs/demo/Demo_iOS.mp4)

## Project Setup

### Requirements

- Android Studio or IntelliJ IDEA with Kotlin Multiplatform support
- Xcode 16+
- JDK 21
- Android SDK configured for API 26+
- CocoaPods

### Install

1. Clone the repository.
2. Open the project root in Android Studio or IntelliJ IDEA and allow Gradle sync to complete.
3. For iOS, install CocoaPods dependencies from [iosApp](iosApp):

```bash
cd iosApp
pod install
```

### Install And Run

#### Android

1. Open [BOOKS](.) in Android Studio.
2. Confirm the project uses JDK 21.
3. Run the `app` configuration on an Android emulator or device.

#### iOS

1. Open [iosApp.xcworkspace](iosApp/iosApp.xcworkspace) in Xcode.
2. Select the `iosApp` scheme.
3. Run the app on an iOS simulator or a connected device.

### Command-Line Build

Build Android from the repository root:

```bash
./gradlew assembleDebug
```

Build the iOS wrapper from the CocoaPods workspace:

```bash
xcodebuild -workspace iosApp/iosApp.xcworkspace -scheme iosApp -configuration Debug -sdk iphonesimulator build
```

## Developer Commands

### How To Run Tests

Run Android unit tests:

```bash
./gradlew testDebugUnitTest
```

Latest recorded unit-test result and summary:
[docs/test](docs/test/README.md)

Run all Android verification checks available through Gradle:

```bash
./gradlew check
```

Run Android instrumentation tests on a connected emulator or device:

```bash
./gradlew connectedDebugAndroidTest
```

Run the iOS app tests from Xcode or from the workspace with `xcodebuild` if tests are added to the iOS target later.

### How To Run Static Analysis

Run Android lint for the project:

```bash
./gradlew lint
```

Run lint only for the debug variant:

```bash
./gradlew lintDebug
```

If you want one Android command for both build validation and checks:

```bash
./gradlew build
```

For iOS static validation, use Xcode build diagnostics from the workspace:

```bash
xcodebuild -workspace iosApp/iosApp.xcworkspace -scheme iosApp -configuration Debug -sdk iphonesimulator build
```

## Features

| Feature | Purpose                       | Key Capabilities                                                                              |
| ------- | ----------------------------- | --------------------------------------------------------------------------------------------- |
| `Home`  | Cross-platform landing screen | Provides direct access to the main workflows and surfaces current sync and connection context |
| `Call`  | Outreach workspace            | Supports filtering, sorting, contact review, and in-app simulated calling flow                |
| `Buy`   | Catalog and wishlist flow     | Supports search, sorting, book detail viewing, and saved wishlist management                  |
| `Sell`  | Inventory listing flow        | Supports offline listing creation, review, and local inventory maintenance                    |
| `Sync`  | Synchronization control       | Shows last sync time, pending changes, network-aware status, and manual sync actions          |

## Documentation

| Topic                      | Description                                                                                                       | Link                                                                                             |
| -------------------------- | ----------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------ |
| `KMP Decision ADR`         | Why Kotlin Multiplatform was chosen over Flutter and React Native for this codebase direction.                    | [docs/adr/0001-kmp-over-flutter-react-native.md](docs/adr/0001-kmp-over-flutter-react-native.md) |
| `Architecture ADR`         | Modular clean architecture, module boundaries, folder structure, dependency flow, and data flow.                  | [docs/adr/0002-modular-clean-architecture.md](docs/adr/0002-modular-clean-architecture.md)       |
| `Dependency Injection ADR` | Why dependency injection is used and why Koin fits the project.                                                   | [docs/adr/0003-dependency-injection-koin.md](docs/adr/0003-dependency-injection-koin.md)         |
| `Network ADR`              | Why a shared Ktor client is used for the network layer and how it keeps Android and iOS behavior consistent.      | [docs/adr/0004-network-ktor.md](docs/adr/0004-network-ktor.md)                                   |
| `Database ADR`             | Why Room is used for local persistence and how it supports the data layer.                                        | [docs/adr/0005-database-room.md](docs/adr/0005-database-room.md)                                 |
| `Offline-First ADR`        | Why offline-first matters here and how pending local changes are handled.                                         | [docs/adr/0006-offline-first.md](docs/adr/0006-offline-first.md)                                 |
| `Error Handling ADR`       | Error-handling strategy for connectivity status, retry behavior, timeout policy, and server-side failure mapping. | [docs/adr/0007-error-handling-and-resilience.md](docs/adr/0007-error-handling-and-resilience.md) |
| `Testing ADR`              | Testing strategy for use cases, repositories, database, network, ViewModels, UI coverage, and the tooling used. | [docs/adr/0008-testing-decision.md](docs/adr/0008-testing-decision.md)                           |
| `Final Project Spec`       | Final reusable implementation spec that captures the architecture contract and lessons learned from this project. | [PROJECT_SPEC.md](PROJECT_SPEC.md)                                                               |
| `Home Sequence`            | Mermaid sequence diagram for the Home feature.                                                                    | [docs/sequences/home.md](docs/sequences/home.md)                                                 |
| `Call Sequence`            | Mermaid sequence diagram for the Call feature.                                                                    | [docs/sequences/call.md](docs/sequences/call.md)                                                 |
| `Buy Sequence`             | Mermaid sequence diagram for the Buy feature.                                                                     | [docs/sequences/buy.md](docs/sequences/buy.md)                                                   |
| `Sell Sequence`            | Mermaid sequence diagram for the Sell feature.                                                                    | [docs/sequences/sell.md](docs/sequences/sell.md)                                                 |
| `Sync Sequence`            | Mermaid sequence diagram for the Sync feature.                                                                    | [docs/sequences/sync.md](docs/sequences/sync.md)                                                 |
| `PR Template`              | Pull request template used for structured engineering review.                                                     | [.github/PULL_REQUEST_TEMPLATE.md](.github/PULL_REQUEST_TEMPLATE.md)                             |

## Project Notes

High-level design details were intentionally moved out of the root `README` and into focused documents so the `README` stays usable as an onboarding entry point, while architecture reasoning and flow diagrams remain easier to maintain independently.
