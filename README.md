# Leave Tracker — Junior Onboarding Starter

Pre-configured **Vue 3 + Spring Boot + PostgreSQL** starter skeleton for the 2-week onboarding project.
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

> Note: [db/init.sql](db/init.sql) runs automatically the first time the Postgres volume is initialized. If you need to reset the database later, run `docker compose down -v && docker compose up -d`.

### 2. Run the Backend (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```

- API: `http://localhost:8080/api/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### 3. Run the Frontend (Vue 3)

```bash
cd frontend
npm install
npm run dev
```

- App: `http://localhost:5173` (proxies `/api/*` requests to `http://localhost:8080`)

## What Is Already Configured (Do Not Re-build)

- PostgreSQL container (`leave_tracker`, user `dev`, password `dev`)
- Spring Boot Data JPA, Validation, PostgreSQL driver, and Swagger UI
- Vue 3 + Vite + Vue Router 4 + Pinia + Axios + Vitest
- `/api/health` endpoint wired to `HomeView.vue` to verify end-to-end connectivity

## API Endpoints

| Method | URL | What it does |
| ------ | --- | ------------ |
| GET | `/api/health` | Check backend health |
| GET | `/api/leave-requests` | List requests with optional `status`, `employeeName`, `page`, and `size` filters |
| GET | `/api/leave-requests/{id}` | Get one request |
| POST | `/api/leave-requests` | Create a request with status `PENDING` |
| PATCH | `/api/leave-requests/{id}/approve` | Approve a `PENDING` request |
| PATCH | `/api/leave-requests/{id}/reject` | Reject a `PENDING` request |

### Leave request filters

```text
GET /api/leave-requests?status=PENDING&employeeName=ali&page=0&size=10
```

- `status`: `PENDING`, `APPROVED`, or `REJECTED`
- `employeeName`: case-insensitive partial match
- `page`: zero-based page index (default `0`)
- `size`: page size (default `10`)

### Create a leave request

```bash
curl -X POST http://localhost:8080/api/leave-requests ^
  -H "Content-Type: application/json" ^
  -d "{\"employeeName\":\"Ali\",\"leaveType\":\"ANNUAL\",\"startDate\":\"2026-12-20\",\"endDate\":\"2026-12-22\",\"reason\":\"Family trip\"}"
```

The request body requires `employeeName`, `leaveType`, `startDate`, `endDate`, and `reason`. Leave types are `ANNUAL`, `SICK`, or `PERSONAL`.

## Run tests

```bash
cd backend
mvn test
```

```bash
cd frontend
npm test
npm run build
```
