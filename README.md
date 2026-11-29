# Grid Maintenance

[![CI](https://github.com/kamilszwaradzki/grid-maintenance/actions/workflows/ci.yml/badge.svg)](https://github.com/kamilszwaradzki/grid-maintenance/actions/workflows/ci.yml)

A system for reporting failures and scheduling inspections of power-grid infrastructure: **sites** (stations), **assets** (equipment), **incidents** (failures), and role-based access for **technicians**, **managers** and **admins**.

## Tech stack

| Layer    | Technology |
|----------|------------|
| Backend  | Java 21, Spring Boot 3.5 (Web, Data JPA, Validation, Security, OAuth2 Resource Server, Actuator), springdoc-openapi |
| Database | PostgreSQL 17, Flyway migrations |
| Frontend | React 19, TypeScript, Vite, TanStack Query, React Hook Form |
| Tests    | JUnit 5, Testcontainers, Playwright |
| Infra    | Docker Compose, GitHub Actions, GHCR, Caddy (HTTPS), nginx |

## Repository layout

```
backend/      Spring Boot API (Maven, ./mvnw)
frontend/     React + TypeScript SPA (Vite), Playwright e2e tests in frontend/e2e
deploy/       production compose file, Caddyfile, .env.example
docker-compose.yml          local development
.github/workflows/ci.yml
```

## Running locally

Requirements: JDK 21, Node 24+, Docker.

**Option A: database in Docker, apps run locally (best for development)**

```bash
docker compose up -d                   # PostgreSQL on localhost:5432
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # API on :8080, demo data
cd frontend && npm install && npm run dev   # UI on http://localhost:5173 (proxies /api to :8080)
```

**Option B: the whole stack in Docker**

```bash
docker compose --profile app up -d --build --wait
# UI:  http://localhost:8081
# API: http://localhost:8080/api/system/info
```

Both options start in demo mode. Log in with one of the demo accounts (password `demo-password-2026`):
`kierownik@demo.local` (manager), `technik@demo.local` (technician), `admin@demo.local` (admin).

If a port is already taken, override it (see `.env.example`), e.g. `DB_PORT=5433 docker compose up -d`.
When you change `DB_PORT`, start the backend with `DB_URL=jdbc:postgresql://localhost:5433/grid_maintenance`.

## Tests

```bash
cd backend && ./mvnw verify            # unit + integration tests (Testcontainers starts its own PostgreSQL)
cd frontend && npm run lint && npm run typecheck
cd frontend && npm run test:e2e        # Playwright; starts the Vite dev server, needs the backend running in demo mode
E2E_BASE_URL=http://localhost:8081 npm run test:e2e   # against the Docker Compose stack
```

## CI

GitHub Actions runs on every push to `main` and on every pull request:

1. **backend**: `./mvnw verify` with Testcontainers
2. **frontend**: lint, type check and production build
3. **e2e**: builds the full stack with Docker Compose and runs Playwright against it
4. **publish** (only `main`, after everything is green): pushes both images to GHCR as `latest` and the commit SHA

## API

Interactive docs (Swagger UI): http://localhost:8080/swagger-ui.html, OpenAPI JSON at `/v3/api-docs`.
Call `POST /api/auth/login` there first; the cookie it sets authenticates the other calls.
Swagger is on in development and off in the production compose file (`SWAGGER_ENABLED`).

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/login` | Log in; sets the `GM_ACCESS_TOKEN` cookie |
| POST | `/api/auth/logout` | Clears the cookie |
| GET | `/api/auth/me` | The logged-in user |
| POST | `/api/auth/password` | Change your own password |
| GET / POST / PUT | `/api/users[/{id}]` | List (manager, admin); create and update (admin) |
| GET | `/api/sites?q=&page=&size=` | Search sites by code or name (paged, `size` ≤ 100) |
| GET / POST / PUT / DELETE | `/api/sites[/{id}]` | Site CRUD; PUT carries the `version` you read; DELETE is `409` while the site has assets |
| GET | `/api/assets?q=&siteId=&status=&page=&size=` | Search assets by serial number or name, optionally of one site or status |
| GET / POST / PUT / DELETE | `/api/assets[/{id}]` | Asset CRUD; DELETE is `409` once the asset has incident history |
| GET | `/api/incidents?siteId=&assetId=&assigneeId=&status=&severity=&page=&size=` | Incidents, newest first, all filters optional |
| GET / POST / PUT | `/api/incidents[/{id}]` | Report and edit incidents (no DELETE: wrong reports are rejected, not erased) |
| POST | `/api/incidents/{id}/actions` | Lifecycle action: `START`, `RESOLVE`, `REOPEN`, `CLOSE`, `REJECT` (see below) |
| PUT | `/api/incidents/{id}/assignee` | Assign to a technician (manager, admin) |
| GET | `/api/incidents/{id}/history` | Every change: who, when, from which status to which, comment |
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
| 401 | Not logged in, token expired or invalid, account disabled |
| 403 | Logged in, but your role or relation to the record does not allow this action |
| 404 | The resource in the URL does not exist |
| 409 | Duplicate code/serial number, stale `version` (optimistic locking), forbidden status transition, delete blocked by dependent records |
| 422 | The body references a resource that does not exist (e.g. unknown `siteId`) |
| 500 | Anything unexpected; the response carries a generic message, details go only to the server log |

## Roles and incident workflow

| | Technician | Manager | Admin |
|---|:-:|:-:|:-:|
| Read everything, report incidents | ✓ | ✓ | ✓ |
| Start work (takes an unassigned incident), resolve own incidents | ✓ | | |
| Assign, reopen, close, reject incidents | | ✓ | ✓ |
| Create and edit sites and assets | | ✓ | ✓ |
| Delete sites and assets, manage users | | | ✓ |

```mermaid
stateDiagram-v2
    [*] --> OPEN: report
    OPEN --> IN_PROGRESS: START (technician)
    OPEN --> CLOSED: REJECT (manager, comment)
    IN_PROGRESS --> RESOLVED: RESOLVE (assignee, comment)
    RESOLVED --> IN_PROGRESS: REOPEN (manager, comment)
    RESOLVED --> CLOSED: CLOSE (manager)
    CLOSED --> [*]
```

The transitions live in one enum, `IncidentAction`: source state, target state, who may do it and whether a comment
is required. A move from the wrong state is `409`, a move you are not allowed to make is `403`. Every change,
including edits and assignments, is appended to `incident_history`, which the application never updates or deletes.
The API returns the actions available to the current user, so the UI shows only buttons that will work.

## Security

- **Authentication**: a JWT signed with HS256, valid for 8 hours (one shift), carried in an `HttpOnly`, `Secure`,
  `SameSite=Strict` cookie, so page scripts, and therefore XSS, cannot read it. API clients may send it as
  `Authorization: Bearer` instead.
- **CSRF**: no token needed. The cookie is `SameSite=Strict`, and the API accepts only JSON bodies, which a cross-site
  form cannot send without a CORS preflight the API never allows.
- **Secrets**: the app refuses to start without `JWT_SECRET` of at least 32 characters. Nothing secret has a default.
- **Passwords**: BCrypt, minimum 12 characters. Login gives the same answer for an unknown email, a wrong password and
  a disabled account, so it does not reveal which accounts exist.
- **Revocation**: the user is loaded from the database on every request, so disabling an account cuts off its
  existing tokens at once, not after they expire.
- **Errors**: unexpected exceptions return a generic message; details go only to the server log.
- **Headers**: Content-Security-Policy (`'self'` only, no inline scripts or styles), `nosniff`, `frame-ancestors 'none'`
  and a strict referrer policy from nginx; HSTS from Caddy.
- **Network**: in production only Caddy publishes ports; the API and the database are reachable only inside the
  Docker network.

Known gaps, deliberately left for later: no rate limiting or lockout on `/api/auth/login` (best done at the proxy),
no refresh tokens (users log in again after 8 hours), and logout clears the cookie but cannot invalidate a token
copied elsewhere before it expires.

## Deployment

CI publishes `ghcr.io/kamilszwaradzki/grid-maintenance-backend` and `-frontend` on every green build of `main`.
On any server with Docker and a domain pointing at it:

```bash
mkdir grid-maintenance && cd grid-maintenance
# copy deploy/docker-compose.prod.yml, deploy/Caddyfile and deploy/.env.example here
cp .env.example .env        # fill in DOMAIN, POSTGRES_PASSWORD, JWT_SECRET, the first admin
docker compose -f docker-compose.prod.yml up -d
```

Caddy gets the HTTPS certificate on its own. To update: `docker compose -f docker-compose.prod.yml pull && docker compose -f docker-compose.prod.yml up -d`.
Set `IMAGE_TAG` to a commit SHA to pin or roll back a release. If the GHCR packages are private, run
`docker login ghcr.io` on the server first, or make the packages public in the repository settings.

## Roadmap

- [x] **Stage 0: skeleton.** Monorepo, PostgreSQL in Docker, Flyway, CI, a smoke test across the whole stack
- [x] **Stage 1: backend CRUD.** Site, Asset, Incident; validation, RFC 9457 errors, paging, Swagger, integration tests (plus early React screens for sites and assets)
- [x] **Stage 2: React frontend.** Lists with URL-driven filters and paging, search as you type, forms with React Hook Form, incident lifecycle screens, TanStack Query for all API calls
- [x] **Stage 3: security and workflow (MVP).** JWT in an HttpOnly cookie, roles, incident state machine with full
  change history, demo mode, production images and compose file with HTTPS
- [ ] Planned inspections, login rate limiting, refresh tokens
