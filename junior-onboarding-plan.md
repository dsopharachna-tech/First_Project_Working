# Junior FullStack Developer — 2-Week Onboarding Plan

Welcome to the team! This plan outlines your first **2 weeks (10 working days)** to get comfortable with our core stack (**Vue 3 + Spring Boot + PostgreSQL**), our engineering conventions, and our code review workflow.

---

## 1. Onboarding Goals
By the end of Week 2, you will be able to:
* Run and debug a full-stack **Vue 3 + Spring Boot + PostgreSQL** app locally using Docker.
* Design clean REST APIs using **DTOs, Bean Validation, and global error handling** (`@RestControllerAdvice`).
* Build reactive **Vue 3 (TypeScript)** views (`<script setup lang="ts">`) backed by **Vuex 4**, **Vue i18n 9**, and **Vue Router 4**.
* Write unit tests (**JUnit 5 + Mockito** and **Vitest**) and go through a real **Pull Request (PR)** review cycle.

---

## 2. Your Starter Project: Mini Leave Request Tracker
Instead of starting with risky production tickets right away, you will build an end-to-end **Leave Request Tracker** using our pre-configured starter skeleton:

* **Full Project Spec:** [2-week-starter-project.md](2-week-starter-project.md)
* **Starter Repository:** [README.md](README.md)

### What Is Already Set Up for You
* `docker-compose.yml` + `db/init.sql` (PostgreSQL 16 with `leave_requests` table and 5 sample rows)
* Spring Boot 3.x backend with `GET /api/health` and Swagger UI
* Vue 3 + TypeScript + Vite + Vuex 4 + Vue i18n 9 + Vue Router 4 frontend with `/api` proxy pre-configured

---

## 3. Schedule & Checkpoints

### Week 1: Setup & Core End-to-End Build
| Day | Focus | Deliverable |
| :--- | :--- | :--- |
| **Day 1** | Local Setup & DB/Entity | Run Postgres via Docker, verify `/api/health` & Vue app, create `LeaveRequest` entity, enums, and repository |
| **Day 2** | Backend Service & DTOs | `LeaveRequestService` (status filter, pagination, date validation, status transitions) + Request/Response DTOs |
| **Day 3** | Backend API & Errors | `LeaveRequestController` (`GET`, `POST`, `PATCH`) + `@RestControllerAdvice` + verify in Swagger UI |
| **Day 4** | Vue 3 Read Flow | Service layer + Vuex module + Dashboard (`/leave/leave-list`) with status tabs, badges, i18n, and loading/empty/error states |
| **Day 5** | Vue 3 Write Flow & Demo | Submit form (`/leave/new`) with backend error display, Approve/Reject actions + **Week 1 Demo** |

### Week 2: Polish, Testing & PR Review
| Day | Focus | Deliverable |
| :--- | :--- | :--- |
| **Day 6** | UX & Filtering Polish | Pagination controls, `employeeName` search box, and confirmation modal before rejecting |
| **Day 7** | Automated Testing | JUnit 5 + Mockito tests for `LeaveRequestService`; Vitest tests for Vuex module / form validation |
| **Day 8** | Docs & Open PR | Update `README.md`, clean up code, and **open your Pull Request** |
| **Days 9–10** | Code Review & Final Demo | Address PR review comments, re-run all tests, and present your **Final Demo** |

---

## 4. Key Engineering Habits We Look For
* **Keep Entities and APIs separate:** Never return or accept JPA `@Entity` classes directly in controllers—always use DTOs.
* **Validate on both sides:** Frontend validation is for user experience; backend `@Valid` + service checks are for data integrity.
* **Handle all UI states:** Every API-driven view should handle **Loading**, **Empty**, and **Error** states cleanly.
* **Keep commits small and readable:** Commit logically as you finish each piece rather than one giant commit on Day 8.

---

## 5. How We Work Together
* **Daily 15-Minute Check-in:** Quick sync each morning to share progress and clear any blockers.
* **The 30-Minute Rule:** If you are stuck on a setup, config, or error for more than 30 minutes, message your mentor—don't burn half a day on a hidden config issue.

---

## 6. Definition of Done (Before Opening Your PR on Day 8)
- [ ] All endpoints work in Swagger UI and from the Vue 3 UI
- [ ] Validation errors from Spring Boot render cleanly under the matching form fields
- [ ] Loading, empty, and error states are handled on the Dashboard
- [ ] `mvn test` passes with unit tests for happy paths and error cases
- [ ] `npm run build` and `npm test` pass without errors
- [ ] `README.md` is up to date and unused debug logs are removed
