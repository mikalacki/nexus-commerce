# ADR-004: Native Mobile Clients (Jetpack Compose & SwiftUI)

- **Status:** Accepted
- **Date:** 2026-12-11

## Context
A primary goal of this portfolio system is demonstrating fluency in platform-specific architectures, concurrency models, and UI toolkits across both major mobile ecosystems.

## Decision
Build two independent native mobile applications:
- **Android (`android-app/`):** Multi-module Kotlin project with Jetpack Compose, Hilt, Room, and UDF (`StateFlow` + `Channel`).
- **iOS (`ios-app/`):** Swift 6 project with SwiftUI, `@Observable` macro, local Swift Package Manager modules, and structured `async/await` concurrency.

## Consequences
- **Positive:** Showcases idiomatic mastery of both Android and iOS ecosystems.
- **Negative:** Requires implementing client-side layers twice, mitigated by sharing the OpenAPI 3.1 contract.
