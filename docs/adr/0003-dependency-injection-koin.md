# ADR 0003: Dependency Injection Through Koin

## Status

Accepted

## Context

BOOKS is split across multiple modules and runtime layers. ViewModels, use cases, repositories, data sources, and sync-related collaborators all need to be assembled consistently. If object creation were spread across the app, wiring would become repetitive and harder to test or review.

## Decision

The project uses dependency injection and adopts `Koin` for runtime composition.

## Why Use Dependency Injection

- It separates object creation from object behavior.
- It keeps feature code focused on business and UI responsibilities instead of construction details.
- It makes unit testing cleaner because dependencies stay constructor-driven.
- It helps preserve module boundaries by routing assembly through a dedicated layer.

## Why Koin

- It is lightweight enough for a modular app without adding unnecessary ceremony.
- Its Kotlin DSL is readable and easy to maintain in a project that already leans heavily on Kotlin conventions.
- It handles ViewModel wiring cleanly.
- It gives the project a practical balance between structure and speed.

## Why Not Avoid A DI Framework

- Manual composition becomes noisy as the module graph grows.
- Repeated wiring logic tends to drift and become inconsistent.
- Construction code mixed into app startup and screens makes the architecture harder to audit.

## Consequences

- The `di` module becomes the single place to inspect runtime assembly.
- Constructor injection remains the main design rule for feature code.
- The project gets clear wiring without paying the cost of a heavier setup than it currently needs.
