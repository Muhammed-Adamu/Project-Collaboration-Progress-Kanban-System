# Progress Report - Project Collaboration and Progress Kanban System

Status: working full-stack web application through Milestone 6. Remaining: ECharts analytics dashboard, testing, change request, peer testing, and defense materials.

## Technology stack

| Layer | Technology |
| --- | --- |
| Frontend | Vue 3 + Vite + JavaScript |
| UI library | Element Plus |
| Routing and state | Vue Router + Pinia |
| HTTP | Axios |
| Backend | Java 17 + Spring Boot 3.3 |
| Data access | Spring Data JPA |
| Security | Spring Security sessions + BCrypt |
| Database | MySQL 8 |
| File storage | Local uploads directory |
| Charts | ECharts (planned next) |

## Architecture

Browser (Vue 3 SPA) -> Spring Boot backend (controllers, services, repositories) -> MySQL plus local file storage.

Design diagrams live in docs/design as editable draw.io files: system architecture, use case, ER, state machine, methodology, and wireframes.

## How components communicate

- The frontend sends HTTP requests as JSON via Axios and the backend returns JSON.
- The Vite dev server proxies /api to http://localhost:8080.
- Login: Spring Security verifies the BCrypt hash and creates a server-side session; the browser stores the cookie.
- The router guard calls GET /api/auth/me on first load to decide between dashboard and sign-in.
- A task status move calls PUT /api/projects/{id}/tasks/{taskId}/status; TaskService checks assignee or leader, then updates MySQL.

## Database

Tables: users, projects, project_members, tasks, project_documents, advisor_feedback.

- Roles are per-project in project_members, not global.
- Overdue is derived, never stored.
- Projects use soft delete via a deleted flag and a Trash view.

## Permission matrix

| Action | Leader | Member | Advisor |
| --- | :---: | :---: | :---: |
| Create, edit, delete project | Yes | No | No |
| Add and manage members | Yes | No | No |
| Create and assign tasks | Yes | No | No |
| Move task status | Yes (any) | Yes (own) | No |
| Upload documents | Yes | Yes | No |
| Download documents | Yes | Yes | Yes (advised) |
| Leave feedback | No | No | Yes (advised) |
| View board and progress | Yes | Yes | Yes (advised) |

## Working features

- Register, sign in, sign out, and profile editing
- Project create, edit, list, soft delete, Trash, restore, and permanent delete
- Member management with per-project roles
- Task cards, Kanban flow, and automatic Overdue badges
- Task completion progress bar
- Document upload, download, and delete
- Advisor feedback comments
- Sample accounts: leader / Leader123, member / Member123, advisor / Advisor123

## Engineering decisions

- BCrypt hashing with seeded accounts hashed at runtime
- Authorization enforced in the backend, not only in the UI
- Derived overdue state so it cannot drift out of sync
- Random stored filenames and controller-mediated downloads
- Small feature-scoped Git commits with development and AI usage logs

## Remaining

- ECharts analytics dashboard
- Testing pass with test cases
- Day 6 instructor change request
- Peer testing with GitHub issues
- Final report, slides, and defense walkthrough
