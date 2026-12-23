# JavaHire — 100% Pure Java Job Portal

An industry-ready, full-stack job portal running **completely on Java 25 LTS & Spring Boot 4** — no Node.js runtime, no separate frontend build step.

## Key Features

- **Job Seekers**: Browse & multi-criteria search/filter open roles, save bookmarks, upload validated PDF/DOC/DOCX resumes (with magic-byte checks), apply with cover note or saved default resume, track interview stages, withdraw applications, and manage profile.
- **Recruiters**: Company profile editor, post/edit/close/delete jobs, applicant pipeline review with resume downloads, interview scheduling, notes, and state-machine stage transitions (`Submitted → In Review → Shortlisted → Interview → Offered / Rejected`).
- **Administrators**: Portal analytics dashboard, **live Java 25 & Virtual Threads telemetry panel**, job moderation queue (Approve/Reject/Close/Feature), user enable/suspend directory, and async audit logs.
- **REST API + OpenAPI 3 / Swagger UI**: Complete JSON APIs under `/api/v1/**` with interactive docs at `/swagger-ui.html` and RFC 7807 `ProblemDetail` error responses.

## Java & Spring Features Showcased

- **Java 25 Virtual Threads** (`spring.threads.virtual.enabled=true`) + virtual-thread `@Async` event executor
- **Sealed Interface & Records** (`DomainEvent`) with **exhaustive switch pattern matching** in `AuditEventListener`
- **Immutable DTO Records** (`PortalDtos`) with Jakarta Bean Validation
- **Enum State Machine** (`ApplicationStatus`) enforcing legal hiring transitions
- **Spring Data JPA Specifications** for dynamic SQL filtering & pagination
- **Flyway** portable versioned SQL migrations (`V1__init_schema.sql`) for both H2 and PostgreSQL
- **Spring Security** dual filter chains (CSRF-protected MVC form login + stateless/Basic REST API) with BCrypt(12) and strict RBAC
- **Hardened File Storage** (`ResumeStorageService`): UUID storage keys, path-traversal prevention, size cap (5 MB), and file magic-byte verification
- **Scheduled Jobs** (`@Scheduled`) automatically closing expired postings
- **Spring Boot Actuator** health/readiness/liveness probes + metrics

## Quick Start (Local)

Requires **JDK 25** (no global Maven install needed — Maven Wrapper is included):

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS / Linux:

```bash
./mvnw spring-boot:run
```

Then open:
- **Portal**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/v3/api-docs
- **Health Probe**: http://localhost:8080/actuator/health
- **H2 Console** (local only): http://localhost:8080/h2-console (`jdbc:h2:file:./data/javahire`)

## Demo Accounts (Seeded Locally)

Disable seeding in production with `APP_SEED_DEMO_DATA=false`:

| Role | Email | Password |
| :--- | :--- | :--- |
| Job Seeker | `alex.dev@javahire.dev` | `Seeker@123` |
| Recruiter | `recruiter@cloudscale.dev` | `Recruiter@123` |
| Administrator | `admin@javahire.dev` | `Admin@123` |

## Run Tests

```powershell
.\mvnw.cmd test
```

## Production Deployment

### Docker Compose (App + PostgreSQL 17)
```bash
docker compose up --build -d
```

### Render.com
Push this repo to GitHub and deploy using the included [render.yaml](render.yaml) Blueprint (provisions web container + managed PostgreSQL).

### Fly.io
```bash
fly launch --no-deploy
fly postgres create
fly postgres attach <db-name>
fly volumes create javahire_resumes --size 1
fly deploy
```

### Railway
Connect the GitHub repo — Railway detects [railway.toml](railway.toml) and `Dockerfile` automatically. Add a PostgreSQL service and set `SPRING_PROFILES_ACTIVE=postgres`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `COOKIE_SECURE=true`, and `APP_SEED_DEMO_DATA=false`.

### CI/CD
GitHub Actions workflow in [.github/workflows/ci.yml](.github/workflows/ci.yml) runs `./mvnw -B verify` on JDK 25 and validates the Docker build on every push and pull request.
