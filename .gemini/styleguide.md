# Nexus E-Commerce Monorepo — AI Code Review & Architecture Styleguide

This repository is a multi-platform E-Commerce portfolio project following **Contract-First (OpenAPI 3.1)** development and strict separation of concerns across all four subprojects.

## 1. General Rules
- **OpenAPI Source of Truth:** Any change to REST endpoints or DTOs in `backend/` MUST stay synchronized with `api-spec/openapi.yaml`.
- **Standardized Errors:** All backend error responses must follow **RFC 9457 (`ProblemDetail`)**.
- **No Hardcoded Secrets:** Flag any hardcoded JWT secrets, passwords, or API keys.

## 2. Backend (`backend/` — Kotlin + Spring Boot 3)
- **Hexagonal Architecture:** `domain/` must contain pure Kotlin only (no Spring/JPA imports). `application/` depends only on `domain/` and ports.
- **Dependency Injection:** Always use constructor injection (`private val`).
- **Concurrency:** Stock deductions must use JPA `@Version` optimistic locking; `POST /orders` must require `Idempotency-Key`.

## 3. Native Android (`android-app/` — Kotlin + Jetpack Compose)
- **Module Boundaries:** `:feature:*` modules must not depend on each other directly.
- **UDF / MVI:** Expose immutable `StateFlow<UiState>` and use `Channel` for one-off events.
- **Security:** Store JWT tokens in EncryptedDataStore / Keystore.

## 4. Native iOS (`ios-app/` — Swift + SwiftUI)
- **State & Concurrency:** Use `@Observable` macro, `@MainActor` on ViewModels, `async/await`, and `actor` for thread-safe token refresh.
- **Security:** Store JWT tokens in the iOS Keychain.

## 5. Web Frontend (`web-frontend/` — TypeScript + React)
- **Feature-Sliced Design (FSD):** Enforce top-to-bottom layer imports (`app` -> `pages` -> `widgets` -> `features` -> `entities` -> `shared`).
- **Type Safety:** Flag `any`; derive API types from `api-spec/openapi.yaml`.
