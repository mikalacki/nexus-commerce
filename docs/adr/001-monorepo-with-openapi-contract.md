# ADR-001: Monorepo with OpenAPI 3.1 Contract-First Development

- **Status:** Accepted
- **Date:** 2026-12-11

## Context
The system consists of a Spring Boot backend and three distinct clients (Native Android, Native iOS, and React Web). Maintaining four separate repositories creates synchronization overhead when API contracts evolve.

## Decision
1. Organize all services, clients, infrastructure configs, and documentation inside a single **monorepo** with scoped GitHub Actions workflows triggered by path filters.
2. Treat `api-spec/openapi.yaml` as the single source of truth for REST contracts.

## Consequences
- **Positive:** Atomic cross-platform pull requests, zero contract drift between backend DTOs and client models, and simplified local onboarding.
- **Negative:** Requires CI path filtering so changes in one client do not trigger unnecessary builds in others.
