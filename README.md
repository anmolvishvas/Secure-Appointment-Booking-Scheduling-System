# Secure Appointment Booking & Scheduling System

**Project root (this repo):** `c:\Users\anmol\Desktop\New folder`

Full-stack reference implementation: **Spring Boot 2.7** (Java 8–compatible), **PostgreSQL**, **MongoDB** (profile images), **Angular 17** (standalone + Material).

## Quick start

### 1. Databases (pick one)

**Option A — Docker (recommended if you have Docker Desktop)**

`docker` only works after you install and start [Docker Desktop for Windows](https://docs.docker.com/desktop/setup/install/windows-install/). Sign in is optional for local use. After install, open Docker Desktop, wait until it says it is running, then in PowerShell:

```powershell
cd c:\Users\anmol\Desktop\New folder
docker compose up -d
```

#### Run the full app with Docker (step by step)

1. **Install and start Docker Desktop** so `docker` works in a new PowerShell window (`docker version` should print client and server info).
2. **Start Postgres + Mongo** from the project folder:
   ```powershell
   cd c:\Users\anmol\Desktop\New folder
   docker compose up -d
   ```
   Wait a few seconds. Check containers: `docker compose ps` (both should be “running”).  
   Postgres is published on host port **55432** (not 5432) so it does not fight a **local** PostgreSQL that often listens on 5432. If **27017** is in use, stop local Mongo or change the port in `docker-compose.yml`.  
   If you **previously** ran `docker compose` with the old Postgres password, recreate the volume so the new password applies: `docker compose down -v` then `docker compose up -d` (**removes local DB data in that volume**).
3. **Run the Spring Boot API** (needs **Java 8+**; no global Maven install required — this repo includes the **Maven Wrapper**):
   ```powershell
   cd c:\Users\anmol\Desktop\New folder\backend
   .\run-mvn.ps1 spring-boot:run "-Dspring-boot.run.profiles=dev"
   ```
   The first run downloads Maven (one-time). If `JAVA_HOME` is not set, `run-mvn.ps1` tries to infer it from `java` on your PATH.  
   **Alternative:** set `JAVA_HOME` to your JDK folder, then run `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"`.  
   **IDE:** open `backend` as a Maven project and run `Application` with VM option `-Dspring.profiles.active=dev`.  
   Defaults match Docker: Postgres **`localhost:55432`** (see `docker-compose.yml`), user/password **`postgres` / `admin`**, DB `appointments`; Mongo `mongodb://localhost:27017/appointments`.
4. **Run the Angular UI** (needs **Node.js**):
   ```powershell
   cd c:\Users\anmol\Desktop\New folder\frontend
   npm install
   npm start
   ```
5. **Open the app:** browser → **http://localhost:4200** (UI) and API **http://localhost:8080** (Swagger: **http://localhost:8080/swagger-ui/index.html**).

**Dev logins** (seeded on first backend start with profile `dev`): `admin@example.com`, `provider@example.com`, or `customer@example.com` — password **`ChangeMe!123`**.

**Stop databases when done:** from the project folder, `docker compose down` (data stays in Docker volumes until you remove them).

#### Troubleshooting: `FATAL: database "appointments" does not exist`

- **Using Docker:** Ensure containers are up (`docker compose ps`). Recreate them after changing compose or passwords: `docker compose up -d` (use `down -v` only if you accept wiping volumes). The app must use **`localhost:55432`** (default in `application-dev.yml`) unless you changed the published port.
- **Using only native PostgreSQL on 5432:** Create the database once, connected to the `postgres` database, e.g. run `backend/scripts/create-appointments-database.sql` in pgAdmin/psql, or:  
  `psql -h localhost -p 5432 -U postgres -d postgres -f backend/scripts/create-appointments-database.sql`  
  Then set `DB_URL=jdbc:postgresql://localhost:5432/appointments` when you start the app.

#### Troubleshooting: `FATAL: password authentication failed for user "postgres"`

The app uses **`postgres` / `admin`** by default (`application-dev.yml`). That error means the server you reached does not accept that password.

1. **Docker volume from an older run** — The first time the Postgres container created its data directory, it stored whatever `POSTGRES_PASSWORD` was then (for example `postgres`). **Later edits to `docker-compose.yml` do not change an existing database password.** Fix either:
   - **Reset the Docker DB** (simplest): from the project folder  
     `docker compose down -v` then `docker compose up -d`  
     (**`-v` deletes the Postgres volume** — Flyway will re-run and dev seed users return.)
   - **Or** keep the old password: start Spring with  
     `$env:DB_PASSWORD="postgres"` (or whatever still works) before `.\run-mvn.ps1 ...`.

2. **Wrong host/port** — Confirm Spring is using **`localhost:55432`** for Docker (see default `DB_URL` in `application-dev.yml`). If you point at **native** PostgreSQL, set `DB_URL`, `DB_USER`, and **`DB_PASSWORD`** to match that install (Windows installer often sets a password you chose, not `admin`).

3. **Stale environment variable** — In PowerShell run `Get-ChildItem Env:DB_*` and clear or fix any `DB_PASSWORD` / `DB_URL` that overrides the file.

**Quick check (optional):** if `psql` is installed,  
`$env:PGPASSWORD='admin'; psql -h localhost -p 55432 -U postgres -d appointments -c "select 1"`  
should succeed when Docker Postgres matches the repo defaults after a fresh `up -d`.

**Option B — No Docker (install servers on Windows)**

1. Install [PostgreSQL for Windows](https://www.postgresql.org/download/windows/) and create a database named `appointments`. Default dev config uses user **`postgres`** and password **`admin`** (override with `DB_USER` / `DB_PASSWORD`).
2. Install [MongoDB Community](https://www.mongodb.com/try/download/community) and run it on the default port `27017`.
3. Set environment variables before starting the backend, or edit `backend/src/main/resources/application-dev.yml`:
   - `DB_URL=jdbc:postgresql://localhost:55432/appointments` (Docker) or your local port if you use a native server
   - `DB_USER` / `DB_PASSWORD`
   - `MONGO_URI=mongodb://localhost:27017/appointments`

The Spring app will create the PostgreSQL schema with Flyway on first run.

### 2. Backend (`backend/`)

   - Copy `.env.example` to `.env` and adjust if needed (or rely on `application-dev.yml` defaults).
   - Run with **dev** profile (seeds `admin@example.com`, `provider@example.com`, `customer@example.com` — password **`ChangeMe!123`**). Use the **Maven Wrapper** (no `mvn` on PATH needed):

   ```powershell
   cd c:\Users\anmol\Desktop\New folder\backend
   .\run-mvn.ps1 spring-boot:run "-Dspring-boot.run.profiles=dev"
   ```

   Or with `JAVA_HOME` already set: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"`. Other goals: `.\run-mvn.ps1 test`, `.\run-mvn.ps1 package`.  
   For a full Maven error chain, use **`.\run-mvn.ps1 -ShowErrors spring-boot:run "-Dspring-boot.run.profiles=dev"`** (do not use raw `-e` in PowerShell — it conflicts with `-ErrorAction`). Or call `.\mvnw.cmd -e spring-boot:run ...` directly.

   - Health: `http://localhost:8080/actuator/health`
   - Swagger UI: `http://localhost:8080/swagger-ui/index.html` (JWT: Authorize → `Bearer <accessToken>`)

### 3. Frontend (`frontend/`)

   ```bash
   cd frontend
   npm install
   npm start
   ```

   Open `http://localhost:4200`. API base URL is `http://localhost:8080` (`src/environments/environment.ts`).

## Architecture (layered)

### Backend flow

```mermaid
flowchart LR
  subgraph client [Client]
    A[Angular HttpClient]
  end
  subgraph boot [Spring Boot]
    C[Controllers]
    S[Services]
    R[Repositories]
  end
  subgraph data [Data]
    PG[(PostgreSQL)]
    MG[(MongoDB)]
  end
  A -->|JWT Bearer| C --> S --> R
  R --> PG
  S --> MG
```

- **Controllers**: DTO in/out, validation, no business rules.
- **Services**: booking rules, overlap checks, status transitions, transactions.
- **Repositories**: JPA + MongoDB.
- **Double-booking**: unique constraint `(provider_id, appointment_date, time_slot)` + transactional writes; `DataIntegrityViolationException` mapped to HTTP 409.
- **Concurrency**: `@Version` on `Appointment` and `AvailabilitySlot` (optimistic locking).
- **Notifications (mock)**: `ApplicationEventPublisher` + `@Async` listener logging confirmations/cancellations.

### JWT authentication flow

```mermaid
sequenceDiagram
  participant U as User
  participant FE as Angular
  participant API as AuthController
  participant AS as AuthService
  participant DB as PostgreSQL
  U->>FE: email / password
  FE->>API: POST /api/auth/login
  API->>AS: authenticate
  AS->>DB: validate user + refresh row
  AS-->>FE: access JWT + opaque refresh token
  FE->>FE: sessionStorage
  FE->>API: API calls + Authorization Bearer access JWT
  API->>API: JwtFilter validates signature
```

- **Access token**: signed JWT (JJWT), short TTL (`app.jwt.access-ttl-minutes`).
- **Refresh token**: opaque string stored in `refresh_tokens` (rotated on `/api/auth/refresh`).
- **Passwords**: BCrypt (`BCryptPasswordEncoder`).
- **Roles**: `ROLE_ADMIN`, `ROLE_PROVIDER`, `ROLE_CUSTOMER` for Spring Security (`CustomUserDetailsService`).

### Booking lifecycle (enum)

`BOOKED` → `CONFIRMED` → `COMPLETED` or `CANCELLED` (with validation in `AppointmentService`).

## Configuration & secrets

| Profile | Config file              | Secrets                         |
|--------|---------------------------|----------------------------------|
| dev    | `application-dev.yml`     | Optional overrides via env      |
| qa     | `application-qa.yml`      | **All** DB/Mongo/JWT via env    |
| prod   | `application-prod.yml`    | **All** DB/Mongo/JWT via env    |

Do not commit real secrets. Use `.env` locally (see `.env.example`).

## Testing & quality

- **Backend**: JUnit 5 + Mockito (`AppointmentServiceTest`, `ProviderServiceOverlapTest`). From `backend/`, run `.\run-mvn.ps1 test` (or `.\mvnw.cmd test` if `JAVA_HOME` is set). **JaCoCo** report: `backend/target/site/jacoco/index.html`.
- **SonarQube**: target **&gt;80%** coverage on critical services, resolve **security hotspots** (no hard-coded prod secrets, validate JWT secret length in `JwtUtil`), avoid **empty catch** blocks.

## API highlights

| Area        | Examples |
|------------|----------|
| Auth       | `POST /api/auth/register`, `/login`, `/refresh` |
| Users      | `GET /api/users/me`, multipart profile image → MongoDB |
| Admin      | `GET/POST /api/admin/users`, `PATCH .../status` |
| Providers  | `GET /api/providers`, `GET /api/providers/{id}/availability?date=` |
| Provider self | `POST/DELETE /api/provider/availability/slots`, holidays |
| Appointments | `POST/GET /api/appointments`, `PATCH .../cancel`, `/reschedule`, `/status` |

---

Java **17+** users may upgrade the backend to Spring Boot 3.x by bumping the parent POM and Jakarta namespace imports.
