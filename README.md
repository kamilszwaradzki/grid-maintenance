# Grid Maintenance

[![CI](https://github.com/kamilszwaradzki/grid-maintenance/actions/workflows/ci.yml/badge.svg)](https://github.com/kamilszwaradzki/grid-maintenance/actions/workflows/ci.yml)

A system for reporting failures and scheduling inspections of power-grid infrastructure: **sites** (stations), **assets** (equipment), **incidents** (failures), and role-based access for **technicians**, **managers** and **admins**.

## Tech stack

| Layer    | Technology |
|----------|------------|
| Backend  | Java 21, Spring Boot 3.5 (Web, Data JPA, Validation, Actuator), springdoc-openapi |
| Database | PostgreSQL 17, Flyway migrations |
| Frontend | React 19, TypeScript, Vite, TanStack Query, React Hook Form |
| Tests    | JUnit 5, Testcontainers, Playwright |
| Infra    | Docker Compose, GitHub Actions |

## Repository layout

```
backend/      Spring Boot API (Maven, ./mvnw)
frontend/     React + TypeScript SPA (Vite), Playwright e2e tests in frontend/e2e
docker-compose.yml
.github/workflows/ci.yml
```

## Running locally

Requirements: JDK 21, Node 24+, Docker.

**Option A: database in Docker, apps run locally (best for development)**

```bash
docker compose up -d                   # PostgreSQL on localhost:5432
cd backend && ./mvnw spring-boot:run   # API on http://localhost:8080
cd frontend && npm install && npm run dev   # UI on http://localhost:5173 (proxies /api to :8080)
```

**Option B: the whole stack in Docker**

```bash
docker compose --profile app up -d --build --wait
# UI:  http://localhost:8081
# API: http://localhost:8080/api/system/info
```

If a port is already taken, override it (see `.env.example`), e.g. `DB_PORT=5433 docker compose up -d`.
When you change `DB_PORT`, start the backend with `DB_URL=jdbc:postgresql://localhost:5433/grid_maintenance`.

## Tests

```bash
cd backend && ./mvnw verify            # unit + integration tests (Testcontainers starts its own PostgreSQL)
cd frontend && npm run lint && npm run typecheck
cd frontend && npm run test:e2e        # Playwright; starts the Vite dev server, needs the backend running
E2E_BASE_URL=http://localhost:8081 npm run test:e2e   # against the Docker Compose stack
```

## CI

GitHub Actions runs on every push to `main` and on every pull request:

1. **backend**: `./mvnw verify` with Testcontainers
2. **frontend**: lint, type check and production build
3. **e2e**: builds the full stack with Docker Compose and runs Playwright against it

## API

Interactive docs (Swagger UI): http://localhost:8080/swagger-ui.html, OpenAPI JSON at `/v3/api-docs`.
Both can be switched off with `SWAGGER_ENABLED=false`.

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/sites?q=&page=&size=` | Search sites by code or name (paged, `size` ≤ 100) |
| GET / POST / PUT / DELETE | `/api/sites[/{id}]` | Site CRUD; PUT carries the `version` you read; DELETE is `409` while the site has assets |
| GET | `/api/assets?q=&siteId=&status=&page=&size=` | Search assets by serial number or name, optionally of one site or status |
| GET / POST / PUT / DELETE | `/api/assets[/{id}]` | Asset CRUD; DELETE is `409` once the asset has incident history |
| GET | `/api/incidents?siteId=&assetId=&status=&severity=&page=&size=` | Incidents, newest first, all filters optional |
| GET / POST / PUT | `/api/incidents[/{id}]` | Report and edit incidents (no DELETE: wrong reports are closed, not erased) |
| PATCH | `/api/incidents/{id}/status` | Lifecycle: `OPEN → IN_PROGRESS / CLOSED`, `IN_PROGRESS → RESOLVED`, `RESOLVED → IN_PROGRESS / CLOSED` |
| GET | `/api/system/info` | App version and current DB schema version |
| GET | `/actuator/health` | Health check (liveness/readiness probes included) |

### Errors

Every error is an [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) `application/problem+json` response.
Validation and uniqueness errors list the offending fields in `errors`:

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Site with code GPZ-KRK-01 already exists",
  "instance": "/api/sites",
  "errors": [{ "field": "code", "message": "Site with code GPZ-KRK-01 already exists" }]
}
```

| Status | When |
|--------|------|
| 400 | Invalid body or parameters |
| 404 | The resource in the URL does not exist |
| 409 | Duplicate code/serial number, stale `version` (optimistic locking), forbidden status transition, delete blocked by dependent records |
| 422 | The body references a resource that does not exist (e.g. unknown `siteId`) |
| 500 | Anything unexpected; the response carries a generic message, details go only to the server log |

## Roadmap

- [x] **Stage 0: skeleton.** Monorepo, PostgreSQL in Docker, Flyway, CI, a smoke test across the whole stack
- [x] **Stage 1: backend CRUD.** Site, Asset, Incident; validation, RFC 9457 errors, paging, Swagger, integration tests (plus early React screens for sites and assets)
- [x] **Stage 2: React frontend.** Lists with URL-driven filters and paging, search as you type, forms with React Hook Form, incident lifecycle screens, TanStack Query for all API calls
- [ ] Authentication and roles
- [ ] Inspection scheduling, ticket workflow, audit trail
