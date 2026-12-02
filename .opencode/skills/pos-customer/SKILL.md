---
name: pos-customer
description: Use when editing the POS Harmoni customer service, customer identity, phone uniqueness, soft delete, sessions and messages, loyalty, campaigns, vouchers, retention analytics, customer transaction events, or WhatsApp delivery adapters.
---

# POS Customer

## Role

Customer-facing bounded context. Database: `db-harmoni-customer`. Owns customer identity,
sessions/messages, loyalty, campaigns, retention analytics, and transaction events. It does not own
cart/checkout or the dashboard page assistant; those live in `ai-service`.

Pair with `pos-platform` for order/customer event contracts.

## Architecture

Hexagonal (ports and adapters). Dependencies point inward; the domain has no Spring, MyBatis, or
Jackson dependencies.

```text
com.harmoni.pos.customer/
├── domain/model + exception
├── application/port/in + port/out + service
├── adapter/in/web                 # REST controllers, DTOs, exception handler
├── adapter/out/messaging          # WhatsApp delivery adapter
├── adapter/out/persistence/mybatis
└── config
```

## Build and run

```bash
./mvnw test
./mvnw spring-boot:run
```

## Domain invariants

- Phone uniqueness includes soft-deleted rows.
- Soft delete sets `deleted_at`; reads/updates filter deleted rows; history is preserved.
- Sessions start `OPEN` and close once; closed sessions reject new messages.
- Session tokens are backend-generated, random, and collision-retried.
- Customer transaction events are idempotent by `orderId`.
- WhatsApp delivery is disabled by default.
- Campaign/voucher redemption must be idempotent and auditable.
- Cart/checkout/chat endpoints are not owned here.

## Workflows

### Add a use case

1. Add domain behavior to the domain model when possible.
2. Add input/output ports and the application service.
3. Implement inbound controller and outbound repository adapter separately.
4. Keep entity ↔ domain mapping in the persistence adapter.
5. Add Bean Validation on request DTOs.
6. Add application tests with mocked output ports.

### Change customer identity rules

1. Update phone uniqueness checks before create/update.
2. Preserve soft-delete behavior and DB uniqueness implications.
3. Add duplicate/not-found/validation tests.
4. Check campaign and loyalty lookups that depend on the customer.

### Change retention/campaign behavior

1. Trace the application service, repository port, and MyBatis adapter.
2. Keep analytics derived from persisted transactions; do not invent metrics.
3. Keep voucher issuance/redemption idempotent.
4. Add tests for segment rules, campaign audiences, and redemption boundaries.

## Pitfalls

- Do not reintroduce cart/chat/checkout into this service; those belong to `ai-service`.
- Do not query deleted customers unintentionally.
- Do not bypass ports with controllers calling mappers directly.
- Do not enable WhatsApp delivery by accident.
- Do not expose customer PII in logs or agent outputs.
- Do not make loyalty/retention writes non-idempotent.

## Verification

- `./mvnw test`
- Test duplicate phone, soft delete, closed-session rejection, and transaction idempotency.
- Exercise endpoints through the gateway with scoped caller headers.
- Verify analytics/campaign changes against seeded test data.
