# Vivlio

Library management system: a Spring Boot REST API (`/`) and a React staff interface (`frontend/`).

- Books, members and membership plans (bronze, silver, gold)
- Loans with due dates, late returns and fines
- Library closed days
- Two roles: **Librarian** (daily desk work) and **Admin** (also manages books, plans and closed days)

## Stack

| Part | Tech |
| --- | --- |
| Backend | Java 25, Spring Boot 4, Spring Security (HTTP Basic), Spring Data JPA, Liquibase, ShedLock |
| Database | PostgreSQL 18 |
| API docs | springdoc OpenAPI (Swagger UI) |
| Frontend | React 19, Vite, served by nginx in Docker |

## Quick start (Docker)

Requires Docker with Compose.

1. Create a `.env` file in the project root (it is git-ignored):

   ```env
   DB_USERNAME=vivlio
   DB_PASSWORD=change-me
   ADMIN_USERNAME=admin
   ADMIN_PASSWORD=change-me-too
   LIBRARIAN_USERNAME=librarian
   LIBRARIAN_PASSWORD=change-me-as-well
   ```

2. Start everything:

   ```bash
   docker compose --profile app up --build
   ```

3. Open:

   | What | URL |
   | --- | --- |
   | Web interface | http://localhost:3000 |
   | API | http://localhost:8080/api |
   | Swagger UI | http://localhost:8080/swagger-ui.html |

   Sign in with the admin or librarian credentials from `.env`.

Database tables are created automatically by Liquibase on first start.
Data lives in the `postgres_data` Docker volume; `docker compose down -v` deletes it.

## Local development

**Backend** (needs JDK 25). Set the variables from `.env` in your shell, then run. The Postgres container is started for you by Spring Boot's Docker Compose support.

```powershell
$env:DB_USERNAME="vivlio"; $env:DB_PASSWORD="change-me"
$env:ADMIN_USERNAME="admin"; $env:ADMIN_PASSWORD="change-me-too"
$env:LIBRARIAN_USERNAME="librarian"; $env:LIBRARIAN_PASSWORD="change-me-as-well"
./gradlew bootRun
```

**Frontend** (needs Node 22+), with the backend running on port 8080:

```bash
cd frontend
npm install
npm run dev        # http://localhost:5173
```

Requests to `/api` are proxied to the backend, so no CORS setup is needed. See [`frontend/README.md`](frontend/README.md) for details.

## Roles

| Action | Librarian | Admin |
| --- | :---: | :---: |
| Search books, view membership plans | yes | yes |
| Register, edit and renew members | yes | yes |
| Check out and return books, pay fines | yes | yes |
| Add, edit and delete books | | yes |
| Delete members | | yes |
| Edit membership plans | | yes |
| Add and remove closed days | | yes |

## Project layout

```
.
├── src/                 Spring Boot backend
├── frontend/            React + Vite web interface (own Dockerfile and nginx.conf)
├── compose.yaml         Postgres, backend and frontend
├── Dockerfile           Backend image
└── build.gradle
```

## Notes

- Authentication is HTTP Basic over plain HTTP in this setup. Put the app behind HTTPS before exposing it beyond your own machine.
- A scheduled job runs daily at 06:00 (`scheduler.check-cron` in `application.yaml`).
