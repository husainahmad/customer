# Harmoni POS Customer Service

Customer-facing bounded context for the Harmoni POS platform. It owns customer
identity, sessions/messages, loyalty, campaigns, retention analytics and
insights. Cart/checkout and the dashboard page assistant are served by
`ai-service` (8086) through the gateway; this service owns sessions and messages
only.

The service is reached through the **gateway**, which validates the JWT and
forwards the caller identity. Its store is `db-harmoni-customer`. The only
outbound HTTP client is the WhatsApp delivery adapter.

## Tech stack

| Concern | Choice |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 3.4.8 (Web MVC, Validation) |
| Persistence | MyBatis 3.0.4 + MySQL (`db-harmoni-customer`) |
| HTTP client | Spring WebFlux `WebClient` (WhatsApp only) |
| API docs | springdoc-openapi 2.8.8 (Swagger UI) |
| Build | Maven (`./mvnw` or `mvn`), GraalVM native plugin |

## Architecture

The service follows a **hexagonal (ports & adapters)** architecture. Dependencies
point inward: adapters depend on the application layer, which depends on the
domain. The domain has no Spring, MyBatis or Jackson dependencies.

```
com.harmoni.pos.customer
├── domain
│   ├── model            # Customer, CustomerSession, CustomerMessage, enums
│   └── exception        # CustomerNotFoundException, DuplicateCustomerException, ...
├── application
│   ├── port.in          # Use-case interfaces + command/query records
│   ├── port.out         # Repository interfaces
│   └── service          # CustomerService, CustomerSessionService, growth services
├── adapter
│   ├── in.web           # REST controllers, DTOs, GlobalExceptionHandler
│   ├── out.messaging    # WhatsApp delivery adapter
│   └── out.persistence.mybatis
│       ├── *Mapper      # MyBatis mapper interfaces
│       ├── entity       # Persistence entities
│       └── repository   # Port implementations (entity ↔ domain mapping)
├── config               # RetentionProperties, SchedulingConfig, WhatsAppProperties
└── CustomerApplication
```

### Layers

- **Domain** — pure Java models with behaviour: `CustomerSession.close()` and
  `isOpen()`, `CustomerMessage.create()` validation, `Customer.updateProfile()`.
- **Application** — use cases, output ports and `@Transactional` services.
- **Adapters in** — REST controllers, request/response DTOs with Bean
  Validation, and `GlobalExceptionHandler` mapping domain exceptions to stable
  error codes.
- **Adapters out** — MyBatis mappers + XML, persistence entities and repository
  adapters; WhatsApp delivery via Meta Cloud API.

## Domain model

| Table | Purpose |
| --- | --- |
| `customers` | Customer identity: `brand_id`, `name`, `phone` (unique), `email`, soft-delete `deleted_at` |
| `customer_sessions` | A session per conversation: `customer_id` (nullable for anonymous), unique `session_token`, `source`, `status` |
| `customer_messages` | Chat history: `session_id`, `role` (`USER`/`ASSISTANT`), `message` |

Retention, loyalty, campaign and insight tables live in the same schema. The
test schema is in `src/test/resources/sql/schema-test.sql`.

### Key rules

- **Phone uniqueness** is enforced before create/update (`DuplicateCustomerException`).
  The check includes soft-deleted rows, because the DB unique key still reserves
  the phone of a deleted customer.
- **Soft delete** — `DELETE /customers/{id}` sets `deleted_at`; reads and updates
  filter `deleted_at IS NULL`. History (sessions/messages) is preserved.
- **Sessions** start `OPEN` and can be closed exactly once. A closed session
  rejects new messages.
- **Session tokens** are 32 random bytes Base64URL-encoded (43 chars), generated
  by the backend, with collision retries.
- **Pagination** is clamped: customers default 20 / max 100; messages default
  50 / max 100; page is zero-based.

## API reference

### Customers

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/v1/customers` | Create a customer (201) |
| `GET` | `/api/v1/customers/{id}` | Get a customer |
| `GET` | `/api/v1/customers?search=&brandId=&page=0&size=20` | Search name/phone/email, paginated |
| `PUT` | `/api/v1/customers/{id}` | Update a customer |
| `DELETE` | `/api/v1/customers/{id}` | Soft delete (204) |

### Customer transactions (internal)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/internal/v1/customer-transactions` | Record an order-created event from the order service outbox; idempotent by `orderId` (200 with `created` flag) |

### Customer growth

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/growth/loyalty/{customerId}` | Loyalty account (balance, lifetime points, tier) |
| `GET` | `/api/v1/growth/loyalty/{customerId}/history` | Point transactions |
| `POST` | `/api/v1/growth/loyalty/{customerId}/redeem` | Redeem points (`{"points": n}`) |
| `GET` | `/api/v1/growth/customers/{customerId}/metrics` | Spend/visit aggregates and segment |
| `POST` | `/api/v1/growth/customers/identities` | Link a phone/device identity to a customer |
| `GET` | `/api/v1/growth/customers/identities/{provider}/{externalId}` | Resolve a customer by identity |

### Campaigns and vouchers

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/v1/campaigns` | Create a campaign with rules (`MIN_SPEND`, `SEGMENT`, `CATEGORY`) |
| `POST` | `/api/v1/campaigns/{id}/activate` | Activate a campaign |
| `POST` | `/api/v1/campaigns/{id}/vouchers` | Issue a voucher to a customer (WhatsApp delivery when enabled) |
| `POST` | `/api/v1/campaigns/vouchers/{code}/redeem` | Redeem a voucher for an order (idempotent by `orderId`) |
| `GET` | `/api/v1/campaigns/vouchers?customerId=` | List a customer's vouchers |

WhatsApp delivery is disabled by default (`harmoni.whatsapp.enabled=false`); set the
`WHATSAPP_*` environment variables and enable it to use the Meta Cloud API adapter.

### Analytics and insights

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/analytics/sales?from=&to=` | Order count, revenue and average order value over an optional range |
| `GET` | `/api/v1/analytics/customers/{customerId}/insights` | SALES / CUSTOMER / RETENTION insights |
| `POST` | `/api/v1/analytics/customers/{customerId}/insights/refresh` | Regenerate insights from current metrics |

Insights are generated automatically on each transaction, alongside loyalty points,
visits, metric roll-up and segment assignment.

### Sessions and messages

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/v1/customer-sessions` | Create a session (`customerId` may be null; token generated by the backend) |
| `GET` | `/api/v1/customer-sessions/{id}` | Get a session |
| `POST` | `/api/v1/customer-sessions/{id}/close` | Close a session |
| `POST` | `/api/v1/customer-sessions/{sessionId}/messages` | Add a message (rejected when the session is closed) |
| `GET` | `/api/v1/customer-sessions/{sessionId}/messages?page=0&size=50` | Message history, ascending, paginated |

### Cart and checkout

Cart operations are handled by `ai-service` through the gateway routes
`/api/v1/customer-sessions/*/cart/**`. This service no longer exposes menu
browsing, AI tool or chat endpoints.

Errors use `ApiErrorResponse` (`timestamp`, `status`, `code`, `message`,
`errors`). Codes: `CUSTOMER_NOT_FOUND` (404), `CUSTOMER_SESSION_NOT_FOUND` (404),
`DUPLICATE_CUSTOMER` (409), `INVALID_CUSTOMER_SESSION` (400),
`INVALID_CUSTOMER_MESSAGE` (400), `VALIDATION_ERROR` (400), `INVALID_REQUEST`
(400), `INTERNAL_ERROR` (500).

## Configuration

Key properties in `src/main/resources/application.yaml`:

```yaml
server:
  port: 8084
  address: 127.0.0.1

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/db-harmoni-customer
    username: ${harmoni.user.db}
    password: ${harmoni.user.password}

mybatis:
  mapper-locations: classpath*:mapper/*.xml
  configuration:
    map-underscore-to-camel-case: true

harmoni:
  user:
    db: pos-user
    password: change-me
  auth:
    jwt:
      secret: ${JWT_SECRET:replace-with-shared-hs256-secret}
      expired-time-ms: 3600000
  retention:
    at-risk-days: ${RETENTION_AT_RISK_DAYS:30}
    lapsed-days: ${RETENTION_LAPSED_DAYS:60}
    recompute-cron: ${RETENTION_RECOMPUTE_CRON:0 0 2 * * *}
    recompute-enabled: ${RETENTION_RECOMPUTE_ENABLED:true}
  whatsapp:
    enabled: ${WHATSAPP_ENABLED:false}
    base-url: ${WHATSAPP_BASE_URL:https://graph.facebook.com/v21.0}
    phone-number-id: ${WHATSAPP_PHONE_NUMBER_ID:}
    access-token: ${WHATSAPP_ACCESS_TOKEN:}
```

Swagger UI is at `/swagger-ui.html`; the OpenAPI document is at `/api-docs`.
The checked-in credentials and secrets are development defaults; override them
per environment.

## Running locally

```bash
# 1. Create db-harmoni-customer with the customer tables
#    (see src/test/resources/sql/schema-test.sql)
# 2. Build and run
./mvnw -DskipTests package
java -jar target/customer-0.0.1-SNAPSHOT.jar
# or
./mvnw spring-boot:run
```

The service listens on `127.0.0.1:8084`. In the full stack it is reached through
the gateway on port `8080`.

## Testing

```bash
./mvnw test
```

Tests cover the application services (Mockito), the controllers
(`@WebMvcTest`), the MyBatis repositories (`@MybatisTest` + H2 in MySQL mode),
and a full-context smoke test.

## Notes

- **Soft delete preserves history.** Customer rows are never hard-deleted.
- **Insights regenerate on every order-created event**, together with loyalty
  points, visit counts, metric roll-ups and segment assignment.
- **No auth in this service.** Authentication is assumed to be handled by the
  gateway; authorization can be added as a filter/interceptor in
  `adapter.in.web` without touching the domain or application layers.
