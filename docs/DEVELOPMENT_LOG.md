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
