# ADR-003: Optimistic Locking and Idempotency Keys for Order Checkout

- **Status:** Accepted
- **Date:** 2026-12-11

## Context
Mobile clients experience intermittent connectivity during checkout, causing automatic retries that can create duplicate orders, while concurrent buyers can cause negative inventory.

## Decision
1. Require a client-generated UUID v4 `Idempotency-Key` header on `POST /api/v1/orders`, enforced via a `UNIQUE` database constraint.
2. Add a `version` column (`@Version` in JPA) to `products` to enforce **optimistic locking**, returning an RFC 9457 `409 Conflict` if stock changed mid-transaction.
3. Persist `product_name_snapshot` and `unit_price_snapshot` on `order_items`.

## Consequences
- **Positive:** Consistent inventory and order records under concurrent load without pessimistic database row locks.
- **Negative:** Clients must generate and persist a retry-scoped `Idempotency-Key` per checkout attempt.
