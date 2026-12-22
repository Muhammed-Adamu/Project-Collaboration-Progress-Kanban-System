# Development Log

## 2026-12-18 — Milestone 1: Project foundation

**Work completed**

- Confirmed Topic 4 scope and grading rubric.
- Inspected the development environment (see ENVIRONMENT_REPORT.md).
- Created the Spring Boot backend skeleton with a layered package structure.
- Added `GET /api/health` with a `@WebMvcTest`.
- Created the Vue 3 frontend shell with router, Pinia, Element Plus and Axios.
- Added a professional dashboard layout that reports live backend status.
- Added the MySQL database creation script.
- Initialized the repository and made the first commits.

**Tests performed**

- Backend build and health test: pending (run `mvn test` on the user machine;
  the agent sandbox cannot reach Maven Central).
- Frontend build: pending (run `npm.cmd run build` on the user machine).

**Issues encountered**

- Two JDKs present (Java 26 on PATH, Java 17 used by Maven). Resolved by
  targeting Java 17.
- PowerShell execution policy blocks `npm.ps1`; resolved by using `npm.cmd`.
- GitHub CLI token invalid; push is blocked until the user re-authenticates.

**Next step**

Review the foundation, run the builds locally, then Milestone 2 (design).

## 2026-12-18 — Milestone 2: Design package (draw.io)

**Work completed**

- Produced six editable draw.io diagrams: system architecture, use case,
  ER diagram, task state machine, development methodology and UI wireframes.
- Documented the permission matrix and open design questions in
  `docs/design/README.md`.
- Added a reproducible generator at `tools/generate_diagrams.py`.

**Verification**

- All six `.drawio` files parsed as valid XML with the expected element counts.

**Next step**

Visual review of the diagrams in draw.io, then answer the three open design
questions before finalizing the schema.

## 2026-12-18 — Milestone 3: Authentication

**Work completed**

- Added Spring Security with session-based authentication.
- Implemented `users` entity, repository and the `users` table in
  `database/schema.sql`.
- Added register, login, logout and current-user (`/api/auth/me`) endpoints.
- Added duplicate username/email and invalid-credential error handling.
- Added a startup seeder for three sample accounts (leader, member, advisor).
- Built login and register views with a Pinia auth store and router guard.
- Made the Axios client session-aware (`withCredentials`) and wired logout
  into the dashboard shell.

**Tests performed**

- Static validation only (XML, JSON, JavaScript syntax). The Maven and npm
  builds must be run on the user machine because the agent sandbox has no
  network access to Maven Central or the npm registry.

**Next step**

Run the backend and frontend locally, sign in as each sample account, then
proceed to projects and membership.

## 2026-12-20 - Milestone 4: Projects and membership

- Added Project and ProjectMember entities with a per-project role enum.
- Added projects and project_members tables to schema.sql.
- Added project CRUD and member management endpoints with leader-only permission checks.
- Added a user-list endpoint for the add-member picker.
- Built the projects list and project detail pages with member management.

## 2026-12-20 - Milestone 5: Tasks and Kanban

- Added Task entity, TaskStatus enum and the tasks table.
- Added task create/list/status/delete endpoints with role checks.
- Overdue is derived in the service, not stored.
- Built a three-column Kanban board with a create-task dialog.

## 2026-12-21 - Project enhancements

- Added soft delete, restore and permanent delete for projects with a trash view.
- Added project name/description editing.
- Added a task completion progress bar to the Kanban board.

## 2026-12-21 - Milestone 6: Documents and feedback

- Added document upload, download, list and delete with role checks.
- Added advisor feedback create, list and delete endpoints.
- Reorganized the project detail page into Board, Members, Documents and Feedback tabs.

## 2026-12-21 - Milestone 7: Analytics charts

- Added a project stats endpoint for completion rate, status counts and member workload.
- Added an ECharts Reports tab with gauge, pie and bar charts.
- Saved the teacher progress report.
