# Technical Decisions

## Architecture

Modular monolith with a clear frontend/backend separation. A monolith is
simpler to build, test and defend than microservices for this scope, while
the layered backend keeps responsibilities clean.

## Backend

- **Java 17 + Spring Boot 3.3.5:** Maven on this machine runs on JDK 17
  (Adoptium). Spring Boot 3.x requires Java 17+, so 17 is the compatible,
  long-term-supported target. Java 26 on PATH is too new and not used.
- **Maven:** standard Spring Boot build tooling.
- **Spring Web:** REST API.
- **Spring Data JPA:** relational mapping without hand-written SQL for
  ordinary CRUD; business logic stays testable.
- **Spring Security + sessions:** chosen for the auth milestone over JWT.
  Sessions are simpler to explain and demonstrate during the live defense.

## Frontend

- **Vue 3 + Vite + JavaScript:** matches the topic's recommended stack.
  JavaScript (not TypeScript) keeps the initial implementation focused.
- **Element Plus:** fast, professional UI components.
- **Pinia + Vue Router + Axios:** state, routing and HTTP.
- **ECharts:** integrated when dashboard data is implemented.

## Database

MySQL 8 with UTF-8 (`utf8mb4`). The schema is introduced in Milestone 2
after the ER design review.

## Deferred decisions

- CSRF handling for session-based auth.
- File storage directory layout and size/type validation rules.
- Deployment target (Railway is a candidate); revisit once the build is
  feature-complete and a public MySQL instance is available.

## Resolved decisions

- Roles are per-project via `project_members.project_role`.
- Advisors are `project_members` rows with role `ADVISOR`; a project may have
  several, added or removed only by the Team Leader.
- Task flow is strict: To Do -> In Progress -> Completed, with no skips.
- Team Leaders may update or complete any task in their project; Members may
  update only tasks assigned to them.
- Overdue is derived, never stored.
