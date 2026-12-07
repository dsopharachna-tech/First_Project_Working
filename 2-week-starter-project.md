# 2-Week Starter Project: Mini Leave Request Tracker (Vue 3 + Spring Boot)

**Goal:** Give a new Junior FullStack Developer a realistic, end-to-end vertical slice using **Spring Boot** and **Vue 3**, practicing API design, validation, state management, error handling, testing, and PR review—without risking production code.

**Timebox:** 10 working days (2 weeks), using the pre-configured `leave-tracker-starter/` skeleton.

---

## 1. Tech Stack

- **Backend:** Java 17+, Spring Boot 3.x (Spring Web, Spring Data JPA, Bean Validation), **PostgreSQL**, JUnit 5 + Mockito
- **Frontend:** **Vue 3** (TypeScript, Composition API, `<script setup lang="ts">`), Vite, Vue Router 4, **Vuex 4**, **Vue i18n 9**, Axios
- **Local Infra:** Docker Compose (for PostgreSQL)
- **API Docs:** Springdoc OpenAPI (Swagger UI)

---

## 2. Database Setup & Schema (PostgreSQL)

Run PostgreSQL locally via `docker-compose.yml` so the junior learns containerized local DB setup:

```yaml
services:
  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: leave_tracker
      POSTGRES_USER: dev
      POSTGRES_PASSWORD: dev
    ports:
      - "5432:5432"
```

Let Hibernate/JPA manage or map the table (`spring.jpa.hibernate.ddl-auto=update` for local dev), or run the SQL below directly in Postgres:

```sql
CREATE TABLE leave_requests (
    id            BIGSERIAL PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    leave_type    VARCHAR(30)  NOT NULL, -- ANNUAL, SICK, PERSONAL
    start_date    DATE         NOT NULL,
    end_date      DATE         NOT NULL,
    reason        VARCHAR(500) NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

---

## 3. Backend API Specification (Spring Boot)

| Method  | Endpoint                                            | Description                                           |
| :------ | :-------------------------------------------------- | :---------------------------------------------------- |
| `GET`   | `/api/leave-requests?status=PENDING&page=0&size=10` | List requests (optional `status` filter + pagination) |
| `GET`   | `/api/leave-requests/{id}`                          | Get a single request by ID                            |
| `POST`  | `/api/leave-requests`                               | Create a new request (always starts as `PENDING`)     |
| `PATCH` | `/api/leave-requests/{id}/approve`                  | Approve a `PENDING` request                           |
| `PATCH` | `/api/leave-requests/{id}/reject`                   | Reject a `PENDING` request                            |

### Key Backend Requirements

1. **DTOs, not Entities:** Never return or accept the JPA `@Entity` directly in controllers. Use `CreateLeaveRequestDto` and `LeaveRequestResponseDto`.
2. **Validation Rules:**
   - `employeeName`: `@NotBlank`, max 100 chars.
   - `leaveType`: Valid enum (`ANNUAL`, `SICK`, `PERSONAL`).
   - `startDate` & `endDate`: `@NotNull`, and `endDate` must be on or after `startDate`.
   - `reason`: `@NotBlank`, max 500 chars.
3. **Business Rules:**
   - Only `PENDING` requests can be approved or rejected; otherwise return `409 Conflict` (or `400 Bad Request`) with a clear message.
4. **Global Error Handling (`@RestControllerAdvice`):**
   Return a consistent JSON error structure for validation and business errors:
   ```json
   {
     "message": "Validation failed",
     "errors": {
       "endDate": "End date must be on or after start date"
     }
   }
   ```

---

## 4. Frontend Specification (Vue)

### Pages & Routes

1. **`/leave/leave-list` (redirected from `/`) — Leave Requests Dashboard (`views/leave/leave101001sc00/leave101001sc00.vue`)**
   - Status filter tabs: `All`, `Pending`, `Approved`, `Rejected`
   - Table or card list showing employee name, type, date range, status badge, and action buttons (`Approve` / `Reject` shown only when `PENDING`)
   - Pagination controls (Previous / Next)
   - Explicit **Loading**, **Empty**, and **Error** states
2. **`/leave/new` — Submit Leave Request Form (`views/leave/leave101002sc00/leave101002sc00.vue`)**
   - Inputs for Employee Name, Leave Type (select), Start Date, End Date, Reason (textarea)
   - Client-side validation + rendering backend field errors under the matching inputs
   - Disable submit button while request is in-flight
   - Redirect back to `/leave/leave-list` on success with a confirmation banner/toast

### Key Frontend Requirements

- **Vite Dev Proxy:** Configure `vite.config.ts` to proxy `/api` to `http://localhost:8080` (avoids CORS hacks during local dev).
- **Service Layer (`src/shared/services/leave-request.service.ts`):** Centralize HTTP calls outside of Vue components.
- **Types & Constants (`src/shared/type/`, `src/shared/constants/`):** Keep TypeScript interfaces and shared constants separated from UI components.
- **Vuex Store (`src/store/modules/LeaveRequestModule.ts`):** Manage list state, loading/error flags, and actions (`fetchRequests`, `fetchRequestById`, `createRequest`, `approveRequest`, `rejectRequest`).
- **Localization (`src/locales/`):** Put UI labels in `en.json`, `km.json`, `ko.json` using `vue-i18n`.

---

## 5. 2-Week Plan (10 Working Days)

### Week 1: Core End-to-End Build

- **Day 1 — Environment & Backend Foundation:**
  - Clone `leave-tracker-starter/`, run `docker compose up -d` (which executes `db/init.sql` and seeds 5 sample records), and verify `GET /api/health` + Swagger UI + Vue dev server.
  - Create `LeaveRequest` entity, enums (`LeaveType`, `LeaveStatus`), and `LeaveRequestRepository` (`JpaRepository`).
- **Day 2 — Backend Service & Validation:**
  - Implement `LeaveRequestService` (status filtering, pagination, date range validation, status transition checks).
  - Create `CreateLeaveRequestDto` and `LeaveRequestResponseDto`.
- **Day 3 — Backend Controller & Error Handling:**
  - Implement `LeaveRequestController` (`GET`, `POST`, `PATCH` endpoints) and `@RestControllerAdvice` for structured validation/business errors.
  - Verify all endpoints in Swagger UI.
- **Day 4 — Frontend Read Flow (Vue 3 + TypeScript + Vuex):**
  - Build `src/shared/services/leave-request.service.ts` and `src/store/modules/LeaveRequestModule.ts` (Vuex).
  - Build the Dashboard (`/leave/leave-list` in `views/leave/leave101001sc00/leave101001sc00.vue`) with status filter tabs, status badges, i18n labels, and loading/empty/error states.
- **Day 5 — Frontend Write Flow & Week 1 Demo:**
  - Build the Submit Leave Request page (`/leave/new` in `views/leave/leave101002sc00/leave101002sc00.vue`) with client validation and backend field error display.
  - Wire up `Approve` and `Reject` buttons with per-row loading states.
  - **Checkpoint (Day 5 Demo):** Walk through the working happy-path app locally with your mentor.

### Week 2: Polish, Testing & Real PR Review

- **Day 6 — Pagination, Search & UX Polish:**
  - Add pagination controls (Previous / Next) and a search box to filter by `employeeName`.
  - Add a confirmation modal before rejecting a request.
- **Day 7 — Backend & Frontend Tests:**
  - Write JUnit 5 + Mockito unit tests for `LeaveRequestService` (happy path, invalid date range, approving an already-rejected request).
  - Write Vitest tests for the Vuex store module or key Vue components/validation.
- **Day 8 — Documentation & Open PR:**
  - Update `README.md` with any new endpoints/instructions, clean up code/console logs, and open a Pull Request.
- **Days 9–10 — Code Review & Final Demo:**
  - **Mentor Review:** Review the PR together—focusing on DTO boundaries, error handling, component structure, and test coverage.
  - Address all PR review comments, re-run tests, and do a final demo.

---

## 6. Optional Stretch Goals (If Ahead of Schedule)/requests/:id`).

- Add a `404` / Not Found page and detail view (`
- Dockerize the Spring Boot backend and Vue frontend in `docker-compose.yml`.
