# Leave Tracker — Junior Onboarding Project

Full-stack **Vue 3 + Spring Boot + PostgreSQL** leave request tracker for the 2-week onboarding project.
See [2-week-starter-project.md](2-week-starter-project.md) for the full feature specification and day-by-day plan, and [junior-onboarding-plan.md](junior-onboarding-plan.md) for the onboarding schedule and Definition of Done.

## Prerequisites

- Java 17+ & Maven 3.9+
- Node.js 20+ & npm
- Docker & Docker Compose

## Quick Start

### 1. Start PostgreSQL

```bash
docker compose up -d
```

- Database: `localhost:5435` (`leave_tracker`, user `dev`, password `dev`)

> Note: [db/init.sql](db/init.sql) runs automatically the first time the Postgres volume is initialized. If you need to reset the database later, run `docker compose down -v && docker compose up -d`.

### 2. Run the Backend (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```

- Health check: `http://localhost:8080/api/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Run the Frontend (Vue 3)

```bash
cd frontend
npm install
npm run dev
```

- App: `http://localhost:5173` (proxies `/api/*` requests to `http://localhost:8080`)

## Tech Stack & Configured Features

- **Database:** PostgreSQL 16 container (`localhost:5435`, DB `leave_tracker`, user `dev`, password `dev`)
- **Backend:** Spring Boot 3, Spring Data JPA, Bean Validation, PostgreSQL driver, Springdoc OpenAPI (Swagger UI), JUnit 5 + Mockito
- **Frontend:** Vue 3, Vite, Vue Router 4, Pinia, Vue i18n (`en`, `km`, `ko`), Axios, Vitest

## Frontend Routes

| Route | Description |
| ----- | ----------- |
| `/` | Redirects to `/leave/leave-list` |
| `/leave/leave-list` | Leave requests dashboard (status filter tabs, employee search, pagination, approve/reject with confirmation modal) |
| `/leave/new` | Submit a new leave request form (client-side & backend field validation) |
| `/leave/detail/:id` | Single leave request detail view |
| `/*` | `404` Not Found page |

## API Endpoints

| Method | URL | Description |
| ------ | --- | ----------- |
| `GET` | `/api/health` | Check backend health |
| `GET` | `/api/leave-requests` | List requests with optional `status`, `employeeName`, `page`, and `size` filters |
| `GET` | `/api/leave-requests/{id}` | Get a single leave request by ID |
| `POST` | `/api/leave-requests` | Create a leave request (starts as `PENDING`, returns `201 Created`) |
| `PATCH` | `/api/leave-requests/{id}/approve` | Approve a `PENDING` request (`409 Conflict` if already processed) |
| `PATCH` | `/api/leave-requests/{id}/reject` | Reject a `PENDING` request (`409 Conflict` if already processed) |

### Query Parameters (`GET /api/leave-requests`)

```text
GET /api/leave-requests?status=PENDING&employeeName=ali&page=0&size=10
```

- `status`: optional — `PENDING`, `APPROVED`, or `REJECTED`
- `employeeName`: optional — case-insensitive partial match
- `page`: optional — zero-based page index (default `0`)
- `size`: optional — page size (default `10`)

### Create a Leave Request (`POST /api/leave-requests`)

```bash
curl -X POST http://localhost:8080/api/leave-requests \
  -H "Content-Type: application/json" \
  -d '{"employeeName":"Ali","leaveType":"ANNUAL","startDate":"2026-12-20","endDate":"2026-12-22","reason":"Family trip"}'
```

Required fields:

- `employeeName`: non-blank, max 100 characters
- `leaveType`: `ANNUAL`, `SICK`, or `PERSONAL`
- `startDate` & `endDate`: ISO date (`YYYY-MM-DD`), with `endDate` on or after `startDate`
- `reason`: non-blank, max 500 characters

### Error Response Format

Validation (`400`), not found (`404`), and invalid status transition (`409`) responses use a consistent JSON structure:

```json
{
  "message": "Validation failed",
  "errors": {
    "endDate": "Start date cannot be after end date."
  }
}
```

## Run Tests & Build

### Backend (JUnit 5 + Mockito)

```bash
cd backend
mvn test
```

### Frontend (Vite & Vitest)

```bash
cd frontend
npm run build
# Run frontend unit tests once *.test.* / *.spec.* files are added:
npm test
```
