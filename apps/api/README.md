# MoniQ API

Spring Boot backend for the MoniQ MVP. This service implements the initial modular monolith for workspace-scoped catalog, inventory, customers, sales, payment review, dashboard, and audit flows.

## Stack

- Java 21
- Spring Boot 3.5
- Spring Web
- Spring Data JPA
- Spring Security with HTTP Basic for the MVP
- Flyway
- PostgreSQL
- Spring Boot Actuator
- springdoc OpenAPI
- JUnit 5 + Spring Boot Test + H2 for integration tests

## Architecture

The codebase follows a feature-first modular monolith layout aligned to the product bounded contexts:

- `workspace`
- `identity`
- `catalog`
- `inventory`
- `customers`
- `sales`
- `paymentreview`
- `dashboard`
- `audit`

Each module keeps the same separation:

- `domain`: framework-free domain records and enums
- `application`: use cases and outbound ports
- `adapters.in.web`: REST controllers
- `adapters.out.persistence`: JPA entities, repositories, and persistence adapters

## Implemented MVP Scope

- Workspace-scoped security model with `owner` and `admin`
- CRUD for products
- CRUD for product variants
- Manual inventory adjustments with audit trail
- CRUD for customers
- Sales creation, listing, and detail lookup
- Payment review registration and lookup
- Atomic `approve payment`
- Payment rejection without inventory mutation
- Inventory movements for manual adjustments and approved sales
- Audit logs for sensitive actions
- Dashboard summary endpoint
- Swagger/OpenAPI documentation
- Actuator health and info endpoints
- Consistent API success/error envelope with `requestId`
- Seeded local users for manual testing

## Critical Flow: Approve Payment

`POST /sales/{saleId}/approve-payment` executes as a single transaction:

1. Locks and validates the sale in `pending`
2. Locks and validates the payment review in `pending_review`
3. Marks the payment review as `approved`
4. Sets `reviewed_by` and `reviewed_at`
5. Marks the sale as `paid`
6. Sets `approved_at`
7. Deducts inventory per sale item
8. Creates inventory movements with `sale_approved`
9. Resolves the pending payment alert
10. Writes an audit log
11. Rolls back the whole operation if any step fails

## Local Run

### Prerequisites

- Java 21 installed
- PostgreSQL running locally

If Maven Wrapper is using a different JDK on Windows, set `JAVA_HOME` explicitly before running commands:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

### Environment

The application reads these variables:

```powershell
$env:MONIQ_DATASOURCE_URL='jdbc:postgresql://localhost:5432/moniq'
$env:MONIQ_DATASOURCE_USERNAME='moniq'
$env:MONIQ_DATASOURCE_PASSWORD='moniq'
$env:MONIQ_SEED_ENABLED='true'
```

### Start

```powershell
.\mvnw.cmd spring-boot:run
```

Service URLs:

- API base: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/api/v1/docs/swagger`
- OpenAPI JSON: `http://localhost:8080/api/v1/docs/api`
- Actuator health: `http://localhost:8080/api/v1/actuator/health`
- Actuator info: `http://localhost:8080/api/v1/actuator/info`

### Seeded Credentials

When `MONIQ_SEED_ENABLED=true` and the database is empty, the app creates one demo workspace and two users:

- `owner@moniq.local` / `ChangeMe123!`
- `admin@moniq.local` / `ChangeMe123!`

## Docker Dev Profile

From the repository root, you can boot the full development stack with Docker:

```powershell
docker compose --profile dev up --build
```

The API service runs with:

- `SPRING_PROFILES_ACTIVE=dev`
- PostgreSQL at `db:5432`
- Flyway enabled
- seed data enabled by default

Useful URLs:

- API base: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/api/v1/docs/swagger`
- Actuator health: `http://localhost:8080/api/v1/actuator/health`

Stop the stack:

```powershell
docker compose --profile dev down
```

## API Conventions

- Success envelope:

```json
{
  "data": {},
  "meta": {
    "requestId": "req_xxx",
    "timestamp": "2026-04-09T12:00:00Z"
  }
}
```

- Error envelope:

```json
{
  "error": {
    "code": "CONFLICT",
    "message": "Only pending sales can be approved",
    "details": "..."
  },
  "meta": {
    "requestId": "req_xxx",
    "timestamp": "2026-04-09T12:00:00Z"
  }
}
```

## Tests

Run the full suite:

```powershell
.\mvnw.cmd test
```

Covered critical cases:

- approve payment happy path
- rollback on insufficient stock
- permission boundary for `owner` vs `admin`
- workspace isolation on sensitive reads

## Decisions and Explicit Deviations

- `users.password_hash` was added even though it was not listed in the business data model. The backend needs a real credential field to support Spring Security.
- JSON-heavy persistence fields such as audit payloads and variant attribute snapshots are stored through JPA as text-compatible columns. This keeps the runtime aligned with PostgreSQL while allowing the test suite to run on H2 without separate migration branches.
- The MVP authentication strategy is HTTP Basic backed by persisted users. It is intentionally simple but keeps authorization and workspace isolation on the backend.

## Not Implemented Yet

- Public storefront
- External integrations
- Advanced fiscal logic
- Multi-warehouse inventory
- Couriers and logistics
- PDF generation
- User management endpoints
