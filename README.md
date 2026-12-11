# Nexus E-Commerce Platform

A full-stack, multi-client E-Commerce system built to demonstrate clean software architecture, contract-first API design, concurrency control, and native cross-platform engineering across **Backend**, **Native Android**, **Native iOS**, and **Web**.

---

## System Architecture

```mermaid
flowchart TB
    subgraph Clients
        AND["Native Android App<br/>(Kotlin, Jetpack Compose, Room)"]
        IOS["Native iOS App<br/>(Swift 6, SwiftUI, Keychain)"]
        WEB["Web Storefront & Admin<br/>(TypeScript, React, FSD)"]
    end

    SPEC[("OpenAPI 3.1 Contract<br/>(api-spec/openapi.yaml)")]

    subgraph Backend ["Backend Service (Kotlin + Spring Boot 3)"]
        API["REST Controllers & Security<br/>(JWT + RFC 9457 ProblemDetail)"]
        APP["Application UseCases<br/>(Order Checkout, Catalog, Cart)"]
        DOM["Pure Kotlin Domain<br/>(Hexagonal Core)"]
    end

    subgraph Infrastructure
        PG[("PostgreSQL 16<br/>(Flyway Migrations)")]
        RD[("Redis 7<br/>(Catalog Cache)")]
    end

    AND & IOS & WEB -->|HTTPS / JSON + Bearer JWT| API
    SPEC -.->|Codegen / Type Safety| AND & IOS & WEB
    API --> APP --> DOM
    APP --> PG
    APP --> RD
```

---

## Tech Stack & Architectural Patterns

| Layer | Technologies | Architecture & Key Patterns |
| :--- | :--- | :--- |
| **Backend** | Kotlin, Java 21, Spring Boot 3, Spring Security, PostgreSQL 16, Redis 7, Flyway, Testcontainers | **Hexagonal Architecture** (Ports & Adapters), Optimistic Locking (`@Version`), Idempotent Checkout (`Idempotency-Key`), JWT Refresh Rotation, RFC 9457 `ProblemDetail` |
| **Android** | Kotlin, Jetpack Compose, Material 3, Hilt, Retrofit, Room, Coil, Coroutines/Flow | **Multi-Module Clean Architecture** (`:app`, `:core:*`, `:feature:*`), UDF / MVI (`StateFlow` + `Channel`), Offline-First Catalog |
| **iOS** | Swift 6, SwiftUI, Swift Concurrency (`async/await`, `actor`), Swift Package Manager, Keychain | **Clean Architecture + MVVM**, `@Observable` macro, Actor-isolated Token Refresh Coalescing, Native `.searchable` & `.sheet` UX |
| **Web** | TypeScript, React, Vite, TanStack Query, Zustand, Tailwind CSS, shadcn/ui, `openapi-typescript` | **Feature-Sliced Design (FSD)**, Generated OpenAPI Client, Customer Storefront & Admin Inventory/Order Dashboard |

---

## Quick Start (Local Development)

### 1. Start Database & Cache
```bash
docker compose up -d
```

### 2. Run Backend Service
```bash
cd backend
./gradlew bootRun
```
- **API Base URL:** `http://localhost:8080/api/v1`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Default Seed Accounts** (password: `Password123!`):
  - Admin: `admin@nexuscommerce.dev`
  - Customer: `kupac@nexuscommerce.dev`

---

## Architecture Decision Records (ADRs)

- [ADR-001: Monorepo with OpenAPI 3.1 Contract-First Development](./docs/adr/001-monorepo-with-openapi-contract.md)
- [ADR-002: Hexagonal Architecture for the Spring Boot Backend](./docs/adr/002-hexagonal-architecture-backend.md)
- [ADR-003: Optimistic Locking and Idempotency Keys for Order Checkout](./docs/adr/003-optimistic-locking-and-idempotency.md)
- [ADR-004: Native Mobile Clients over Cross-Platform Frameworks](./docs/adr/004-native-mobile-clients-over-cross-platform.md)
