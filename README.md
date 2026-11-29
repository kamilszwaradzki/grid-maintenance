# Grid Maintenance

[![CI](https://github.com/kamilszwaradzki/grid-maintenance/actions/workflows/ci.yml/badge.svg)](https://github.com/kamilszwaradzki/grid-maintenance/actions/workflows/ci.yml)

A system for reporting failures and scheduling inspections of power-grid infrastructure: **stations**, **devices**, **tickets** (failures and inspections), and role-based access for **technicians**, **managers** and **admins**.

## Tech stack

| Layer    | Technology |
|----------|------------|
| Backend  | Java 21, Spring Boot 3.5 (Web, Data JPA, Validation, Actuator) |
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

## API (so far)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/system/info` | App name, version and the current DB schema version |
| GET | `/actuator/health` | Health check (liveness/readiness probes included) |

## Roadmap

- [x] **Stage 0: skeleton.** Monorepo, PostgreSQL in Docker, Flyway, CI, a smoke test across the whole stack
- [ ] Domain: stations, devices, tickets
- [ ] Authentication and roles (technician / manager / admin)
- [ ] Inspection scheduling, ticket workflow, audit trail
