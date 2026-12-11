# ADR-002: Hexagonal Architecture (Ports & Adapters) for Backend

- **Status:** Accepted
- **Date:** 2026-12-11

## Context
Traditional layered architectures frequently leak JPA entity annotations and HTTP concerns directly into core business rules.

## Decision
Structure `backend/` using **Hexagonal Architecture**:
- `domain/`: Pure Kotlin models and domain exceptions with zero framework dependencies.
- `application/`: UseCase implementations orchestrating domain logic through incoming and outgoing port interfaces.
- `infrastructure/`: Adapters for REST controllers, Spring Security, JPA repositories, and Redis caching.

## Consequences
- **Positive:** Core business rules can be verified with fast, framework-free unit tests.
- **Negative:** Introduces explicit mapping overhead between domain models and JPA/REST DTOs.
