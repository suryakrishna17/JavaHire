<div align="center">
  [![Typing SVG](https://readme-typing-svg.demolab.com?font=Plus+Jakarta+Sans&weight=800&size=28&duration=3200&pause=900&color=0369A1&center=true&vCenter=true&width=780&lines=JavaHire+%E2%80%94+100%25+Pure+Java+Codebase+Job+Portal;Java+25+LTS+%2B+Spring+Boot+4+%2B+Virtual+Threads;Zero+HTML+%C2%B7+Zero+CSS+%C2%B7+Zero+JS+Files+%C2%B7+Pure+Java+DSL;90%2B+Live+Jobs+Across+All+Categories+%C2%B7+Neon+Postgres)](https://github.com/suryakrishna17/JavaHire)

  <br/>

  *An industry-ready, full-stack job portal whose **entire codebase is written in Java** — custom XSS-safe HTML5 DSL, embedded theme & SVG icons, Spring Boot 4 backend, REST API, Flyway migrations, live multi-category job aggregation, and runtime telemetry.*

  <br/>

  [![Live Demo](https://img.shields.io/badge/Live_Demo-Render-46E3B7?style=for-the-badge&logo=render&logoColor=black)](https://javahire-job-portal.onrender.com)
  [![Java 25](https://img.shields.io/badge/Java_25_LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
  [![Spring Boot](https://img.shields.io/badge/Spring_Boot_4.0.11-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
  [![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)](https://spring.io/projects/spring-security)
  [![PostgreSQL](https://img.shields.io/badge/Neon_PostgreSQL_18-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://neon.tech/)
  [![OpenAPI](https://img.shields.io/badge/OpenAPI_3.1-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)](https://swagger.io/)
  [![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)
  [![CI](https://img.shields.io/github/actions/workflow/status/suryakrishna17/JavaHire/ci.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=CI)](https://github.com/suryakrishna17/JavaHire/actions)
  [![License: MIT](https://img.shields.io/badge/License-MIT-0369A1?style=for-the-badge)](LICENSE)

</div>

---

## 🌐 Live Deployment

Try **JavaHire** live right now — running **Java 25 LTS + Spring Boot 4.0.11 + PostgreSQL** on Render:

- **Live Portal**: https://javahire-job-portal.onrender.com
- **Browse Jobs**: https://javahire-job-portal.onrender.com/jobs
- **Swagger UI (OpenAPI 3.1)**: https://javahire-job-portal.onrender.com/swagger-ui.html
- **Health Probe**: https://javahire-job-portal.onrender.com/actuator/health

> *(Free-tier instances spin down after inactivity — first request may take ~50s to wake up. Click **Fill** on `/login` to explore Seeker, Recruiter, or Admin accounts instantly.)*

---

## ⚡ Why JavaHire?

Unlike traditional Spring apps split across `.html` templates, `.js` bundles, and `.css` files, **JavaHire's entire `src/` codebase is pure Java** (65 `.java` files, **0 `.html`**, **0 `.css`**, **0 `.js`**, **0 `.svg`** — only 2 Flyway SQL migrations and 3 `.properties` configs):

- **Pure Java HTML5 Component DSL (`Html.java`)**: Zero-dependency, strongly-typed, XSS-safe-by-default view layer replacing Thymeleaf completely (smaller JAR, faster startup on 512 MB RAM).
- **Zero JavaScript & Zero Static Files**: Mobile navigation uses native HTML5 `<details>`, the recruiter signup toggle uses pure CSS `:has()`, and `/css/app.css` + `/favicon.svg` are served directly from `JavaHireTheme.java` and `JavaHireIcons.java`.
- **All Job Categories Live**: Automatically aggregates real roles across **Engineering, Design, Marketing, Sales, Finance, Product, Support, HR, Operations, QA, Writing, and Security** from **Remotive**, **Jobicy**, and **Arbeitnow** every 6 hours on Java 25 Virtual Threads — alongside direct JavaHire recruiter postings with resume upload & interview pipelines.

<div align="center">
  <img src="docs/screenshots/swagger-ui.png" alt="JavaHire OpenAPI 3.1 Swagger UI" width="880" />
  <br/>
  <sub><i>Interactive OpenAPI 3.1 REST API Explorer powered by SpringDoc OpenAPI v3</i></sub>
</div>

---

## 🚀 Platform Roles & Capabilities

| Role | What They Can Do |
| :--- | :--- |
| **👤 Job Seeker** | Search & filter open roles by keyword, specialty, location, work mode, type, experience, and minimum salary; bookmark/save jobs; upload a default resume or per-application PDF/DOC/DOCX resume; submit applications with cover notes; track real-time interview schedules & recruiter notes; withdraw eligible applications; edit profile & skills. |
| **🏢 Recruiter** | Manage company profile & branding; post, edit, close, or delete job listings; view applicant pipelines per role; download candidate resumes securely; leave recruiter notes; schedule UTC interviews; advance candidates through the enforced state machine (`Submitted → In Review → Shortlisted → Interview → Offered / Rejected`). |
| **🛡️ Administrator** | Inspect portal-wide KPIs & breakdown charts (jobs by specialty, applications by stage); monitor **Live Java 25 & Virtual Threads Telemetry** (JDK version, heap usage, active threads, CPU cores, DB product, uptime); moderate pending job postings (Approve, Reject, Close, Feature); enable/suspend user accounts; inspect immutable async audit logs. |
| **⚙️ REST API Consumers** | Full JSON APIs under `/api/v1/**` with interactive **Swagger UI** (`/swagger-ui.html`), raw OpenAPI 3.1 spec (`/v3/api-docs`), HTTP Basic & session auth, and RFC 7807 `ProblemDetail` error payloads. |

---

## ☕ Every Aspect of Modern Java Showcased

JavaHire maps real enterprise Java patterns directly to working production code:

| Java / Spring Concept | Implementation in JavaHire | File |
| :--- | :--- | :--- |
| **Pure Java HTML5 DSL** | Zero-dependency sealed `Node` AST with strict HTML escaping & `javascript:` URL blocking | [`Html.java`](src/main/java/com/javahire/ui/Html.java) · [`LayoutView.java`](src/main/java/com/javahire/ui/LayoutView.java) |
| **Pure Java Assets (CSS/SVG)** | Theme stylesheet & SVG icons served straight from Java with HTTP cache headers | [`JavaHireTheme.java`](src/main/java/com/javahire/ui/JavaHireTheme.java) · [`AssetController.java`](src/main/java/com/javahire/ui/AssetController.java) |
| **Live Multi-API Job Sync** | `RestClient` + Virtual Thread startup/scheduled aggregation from Remotive, Jobicy & Arbeitnow | [`ExternalJobSyncService.java`](src/main/java/com/javahire/service/ExternalJobSyncService.java) |
| **Java 25 Virtual Threads** | Enabled globally for web requests & `@Async` event executor (`Executors.newVirtualThreadPerTaskExecutor()`) | [`application.properties`](src/main/resources/application.properties) · [`AsyncConfig.java`](src/main/java/com/javahire/config/AsyncConfig.java) |
| **Sealed Interfaces & Records** | Algebraic `DomainEvent` hierarchy with 6 immutable event record subtypes | [`DomainEvent.java`](src/main/java/com/javahire/domain/DomainEvent.java) |
| **Exhaustive Pattern Matching** | `switch` pattern matching over sealed events without a `default` branch | [`AuditEventListener.java`](src/main/java/com/javahire/service/AuditEventListener.java) |
| **Immutable DTO Records + Validation** | Record request/response payloads validated with Jakarta Bean Validation | [`PortalDtos.java`](src/main/java/com/javahire/dto/PortalDtos.java) |
| **Enum State Machine** | `switch` expression encoding legal recruiter stage transitions & withdrawability | [`ApplicationStatus.java`](src/main/java/com/javahire/domain/ApplicationStatus.java) |
| **Configuration Properties Record** | Type-safe validated binding for upload directory & max byte limits | [`ResumeStorageProperties.java`](src/main/java/com/javahire/config/ResumeStorageProperties.java) |
| **Spring Data JPA Specifications** | Dynamic composable SQL predicates for multi-facet search & sorting | [`JobService.java`](src/main/java/com/javahire/service/JobService.java) |
| **Flyway Versioned Migrations** | Portable SQL schema compatible with both **H2 (PG mode)** and **PostgreSQL 17** | [`V1__init_schema.sql`](src/main/resources/db/migration/V1__init_schema.sql) |
| **Dual Spring Security Chains** | CSRF-protected form login for Thymeleaf + HTTP Basic/session chain for `/api/**` | [`SecurityConfig.java`](src/main/java/com/javahire/config/SecurityConfig.java) |
| **Hardened File Storage** | UUID storage keys, normalized path-traversal guard, size cap, magic-byte PDF/DOC/DOCX checks | [`ResumeStorageService.java`](src/main/java/com/javahire/service/ResumeStorageService.java) |
| **RFC 7807 ProblemDetail Errors** | Standardized REST error responses via `@RestControllerAdvice` | [`ApiExceptionHandler.java`](src/main/java/com/javahire/api/ApiExceptionHandler.java) |
| **Scheduled Background Jobs** | `@Scheduled` hourly sweep automatically closing past-deadline roles | [`JobService.java`](src/main/java/com/javahire/service/JobService.java) |
| **Observability & Runtime Telemetry** | Spring Boot Actuator probes (`readiness`/`liveness`) + `ManagementFactory` JVM metrics | [`AnalyticsService.java`](src/main/java/com/javahire/service/AnalyticsService.java) |

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    Client["Browser / REST Client / Swagger UI"] --> Sec["Dual Spring Security Filter Chains (MVC + API)"]

    subgraph JVM["Java 25 LTS · Spring Boot 4.0.11 (Virtual Threads Enabled)"]
        Sec --> MVC["Web MVC Controllers (Thymeleaf SSR)"]
        Sec --> API["REST Controllers (/api/v1/** · RFC 7807)"]
        Sec --> ACT["Actuator Probes (/actuator/health, metrics)"]

        MVC --> SVC["Service Layer (Transactions & State Machine)"]
        API --> SVC

        SVC --> SPEC["Spring Data JPA + Specifications"]
        SVC --> STOR["ResumeStorageService (Magic-Byte + UUID)"]
        SVC --> PUB["ApplicationEventPublisher"]
        SCHED["@Scheduled Expiry Sweep"] --> SVC

        PUB -->|"Sealed DomainEvent"| ASYNC["@Async AuditEventListener (Virtual Threads)"]
    end

    SPEC --> DB[("H2 (Local) / PostgreSQL 17 (Prod) · Flyway V1")]
    ASYNC --> DB
    STOR --> FS[("Persistent Resume Volume")]
```

---

## 🔌 REST API Reference

Interactive explorer available at **`/swagger-ui.html`** (spec at **`/v3/api-docs`**).

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Public | Register a new `SEEKER` or `RECRUITER` account (`ADMIN` blocked) |
| `GET` | `/api/v1/auth/me` | Authenticated | Get the current user's profile |
| `GET` | `/api/v1/jobs` | Public | Search, filter, sort, and paginate open jobs |
| `GET` | `/api/v1/jobs/{id}` | Public | Full job posting & company details |
| `POST` | `/api/v1/jobs` | `RECRUITER` / `ADMIN` | Create a new job posting |
| `PUT` | `/api/v1/jobs/{id}` | Owner / `ADMIN` | Update an existing job posting |
| `DELETE` | `/api/v1/jobs/{id}` | Owner / `ADMIN` | Delete a job posting |
| `GET` | `/api/v1/applications/me` | `SEEKER` | List current seeker's applications |
| `GET` | `/api/v1/applications/job/{jobId}` | Owner / `ADMIN` | List applicants for a posted job |
| `POST` | `/api/v1/applications/job/{jobId}` | `SEEKER` | Apply with multipart resume upload or saved default resume |
| `PATCH` | `/api/v1/applications/{id}/stage` | Owner / `ADMIN` | Advance hiring stage, add notes, schedule interview |
| `POST` | `/api/v1/applications/{id}/withdraw` | `SEEKER` | Withdraw an active application |
| `GET` | `/api/v1/admin/stats` | `ADMIN` | Portal-wide KPIs and category/stage distributions |
| `GET` | `/api/v1/admin/runtime` | `ADMIN` | Live JVM 25, Virtual Threads, heap & DB snapshot |
| `PATCH` | `/api/v1/admin/jobs/{id}/moderate` | `ADMIN` | Approve, reject, close, or feature a job |
| `PATCH` | `/api/v1/admin/users/{id}/enabled` | `ADMIN` | Enable or suspend a user account |

---

## 🔒 Security Highlights

- **Password Hashing**: BCrypt with cost factor `12` (`BCryptPasswordEncoder(12)`).
- **CSRF & Headers**: CSRF enabled for all Thymeleaf browser flows; `SameSite=Lax`, `HttpOnly` session cookies, `X-Content-Type-Options`, `Strict-Origin-When-Cross-Origin` referrer policy, and same-origin frame policy.
- **Authorization**: Self-registration as `ADMIN` is rejected at the service layer; recruiters can only mutate their own jobs and view applicants for their own postings; resume downloads verify ownership/role before streaming.
- **Upload Safety**: Rejects files larger than `5 MB`, enforces `.pdf` / `.doc` / `.docx` allowlist, validates actual file header **magic bytes** (`%PDF`, OLE2, ZIP), stores files under random UUID keys, and blocks path traversal (`..`, `/`, `\`).
- **Production Controls**: `application-postgres.properties` disables H2 console, enables Thymeleaf caching, enforces secure proxy headers, restricts Actuator exposure to `health,info,metrics`, and supports disabling demo seeding via `APP_SEED_DEMO_DATA=false`.

---

## 📁 Project Structure

```text
JavaHire/
├── .github/workflows/ci.yml           # GitHub Actions CI (JDK 25 verify + Docker build)
├── docs/screenshots/                  # Verified README screenshots
├── src/
│   ├── main/
│   │   ├── java/com/javahire/
│   │   │   ├── JavaHireApplication.java
│   │   │   ├── api/                   # REST controllers & RFC 7807 ProblemDetail handler
│   │   │   ├── config/                # Security, Async Virtual Threads, OpenAPI, Storage props
│   │   │   ├── domain/                # JPA entities, enums, state machine & sealed DomainEvent
│   │   │   ├── dto/                   # Immutable Java Records (PortalDtos)
│   │   │   ├── repository/            # Spring Data JPA repositories & Specifications
│   │   │   ├── service/               # Core business logic, live feed sync, storage, analytics, audit
│   │   │   ├── ui/                    # Pure Java HTML5 DSL, views, theme CSS & SVG icons (0 .html/.css/.js!)
│   │   │   └── web/                   # Pure Java MVC controllers & global error handler
│   │   └── resources/
│   │       ├── db/migration/          # Flyway V1 + V2 migrations (H2 & PostgreSQL)
│   │       ├── application.properties
│   │       └── application-postgres.properties
│   └── test/java/com/javahire/        # Integration, security, storage & state-machine tests
├── Dockerfile                         # Multi-stage Temurin JDK/JRE 25 layered container
├── docker-compose.yml                 # App + PostgreSQL 17 + persistent resume volume
├── render.yaml                        # Render.com Blueprint
├── fly.toml                           # Fly.io configuration
├── railway.toml                       # Railway configuration
├── .env.example                       # Production environment variable template
├── pom.xml                            # Maven build (Spring Boot 4.0.11, Java 25)
└── mvnw / mvnw.cmd                    # Maven Wrapper (no global Maven required)
```

---

## 🛠️ Tech Stack

<div align="center">
  <img src="https://skillicons.dev/icons?i=java,spring,postgres,docker,githubactions&theme=dark" alt="JavaHire Tech Stack" />
</div>

| Layer | Technology |
| :--- | :--- |
| **Language & Runtime** | Java 25 LTS (Virtual Threads, Records, Sealed Interfaces, Pattern Matching) |
| **Backend Framework** | Spring Boot 4.0.11 (WebMVC, Security, Data JPA, Validation, Actuator, Scheduling, Async) |
| **Frontend (100% Pure Java)** | Custom Java 25 HTML5 DSL (`Html.java`) + Java-served Flat CSS (`JavaHireTheme`) + SVG icons (`JavaHireIcons`) — zero `.html`/`.css`/`.js` files |
| **Database & Migrations** | H2 (local file-backed, PostgreSQL mode) · PostgreSQL 17 (production) · Flyway |
| **API Documentation** | SpringDoc OpenAPI v3 (`3.1.1`) · Swagger UI · OpenAPI 3.1 |
| **Testing & CI** | JUnit 5 · Spring Boot Test · GitHub Actions |
| **Container & Cloud** | Multi-stage Docker (Temurin 25) · Docker Compose · Render · Railway · Fly.io |

---

## ⚡ Quick Start (Local)

**Prerequisite:** JDK 25 installed (`JAVA_HOME` pointing to your JDK 25 directory). No global Maven install is required — the Maven Wrapper is included.

```bash
# Clone the repository
git clone https://github.com/suryakrishna17/JavaHire.git
cd JavaHire

# Run on macOS / Linux
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Open:
- **Portal**: `http://localhost:8080`
- **Browse Jobs**: `http://localhost:8080/jobs`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
- **Health Check**: `http://localhost:8080/actuator/health`
- **H2 Console** *(local only)*: `http://localhost:8080/h2-console` (`jdbc:h2:file:./data/javahire`)

### Demo Accounts (Seeded Automatically Locally)

Click the one-click **Fill** buttons on `/login` to explore each role immediately.  
> Disable demo seeding in production by setting **`APP_SEED_DEMO_DATA=false`**.

| Role | Email | Password |
| :--- | :--- | :--- |
| Job Seeker | `alex.dev@javahire.dev` | `Seeker@123` |
| Recruiter | `recruiter@cloudscale.dev` | `Recruiter@123` |
| Administrator | `admin@javahire.dev` | `Admin@123` |

---

## 🧪 Running Tests & Building the JAR

```bash
# Run unit & Spring Boot integration tests
./mvnw -B test

# Build the layered production JAR
./mvnw -B clean package -DskipTests
java -jar target/job-portal-1.0.0.jar
```

On Windows: `.\mvnw.cmd -B test` (if Maven hits IPv6 resolution hiccups on Windows, pass `"-Djava.net.preferIPv4Stack=true"`).

---

## 🌍 Live Production Deployment

### Option 1: Docker Compose (App + PostgreSQL 17)
```bash
cp .env.example .env
# Edit POSTGRES_PASSWORD and other settings in .env
docker compose up --build -d
```

### Option 2: Render.com (Blueprint)
1. In Render, choose **New → Blueprint**.
2. Connect **`suryakrishna17/JavaHire`**.
3. Render detects [`render.yaml`](render.yaml) and provisions both the Dockerized Java service and managed PostgreSQL with health checks at `/actuator/health/readiness`.

### Option 3: Railway
1. Create a new project from **`suryakrishna17/JavaHire`** — Railway detects [`railway.toml`](railway.toml) and `Dockerfile`.
2. Attach a PostgreSQL plugin and set `SPRING_PROFILES_ACTIVE=postgres`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `COOKIE_SECURE=true`, and `APP_SEED_DEMO_DATA=false`.

### Option 4: Fly.io
```bash
fly launch --no-deploy
fly postgres create
fly postgres attach <db-name>
fly volumes create javahire_resumes --size 1
fly deploy
```

### Environment Variables

See [`.env.example`](.env.example) for the complete template:

| Variable | Default | Purpose |
| :--- | :--- | :--- |
| `PORT` | `8080` | HTTP server port |
| `SPRING_PROFILES_ACTIVE` | *(default H2)* | Set to `postgres` for production |
| `SPRING_DATASOURCE_URL` | `jdbc:h2:file:./data/javahire...` | JDBC connection URL |
| `SPRING_DATASOURCE_USERNAME` | `sa` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | *(empty)* | Database password |
| `UPLOAD_DIR` | `./data/resumes` | Persistent resume storage path |
| `APP_SEED_DEMO_DATA` | `true` | Seed demo users/jobs on empty DB (`false` in prod) |
| `APP_AUTO_APPROVE_JOBS` | `false` | Auto-approve recruiter postings without admin review |
| `COOKIE_SECURE` | `false` | Set to `true` behind HTTPS in production |

---

## 🗺️ Roadmap

- [ ] SMTP / JavaMail email notifications on application submission & interview scheduling
- [ ] OAuth2 / Google Sign-In alongside local BCrypt auth
- [ ] Server-Sent Events (SSE) live notification feed for applicants & recruiters
- [ ] Testcontainers PostgreSQL integration test suite in CI
- [ ] Full-text search indexing with PostgreSQL `tsvector`

---

## 📄 License

Distributed under the **MIT License** — see [`LICENSE`](LICENSE) for details.

<div align="center">
  <sub>Built with Java 25 & Spring Boot 4 by <a href="https://github.com/suryakrishna17"><strong>Surya Krishna</strong></a></sub>
</div>
