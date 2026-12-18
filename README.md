# Project Collaboration & Progress Kanban System

An individual university software engineering project (Topic 4) that
provides role-based project collaboration: Kanban task boards, progress
tracking, document archiving and faculty advisor feedback.

## Current status

Milestone 1 (project foundation) is in progress. The backend and frontend
skeletons exist, but no authentication or business features are implemented
yet.

## Technology stack

- Backend: Java 17, Spring Boot 3.3, Spring Web, Spring Data JPA, Maven
- Frontend: Vue 3, Vite, Vue Router, Pinia, Element Plus, Axios
- Database: MySQL 8
- Charts: Apache ECharts (added in a later milestone)

## Prerequisites

- JDK 17 (configured as the project SDK and Maven runtime)
- Maven 3.9+
- Node.js 18+ and npm
- MySQL 8 running locally

## Folder structure

```
backend/   Spring Boot application (com.kanban)
frontend/  Vue 3 application
database/  MySQL setup and initialization scripts
docs/      Project specification and engineering records
```

## Setup

### 1. Database

Create the database by running `database/init.sql` (see `database/README.md`).

### 2. Backend

```powershell
cd backend
$env:DB_PASSWORD = "your-mysql-password"
mvn spring-boot:run
```

The health endpoint is available at `http://localhost:8080/api/health`.

### 3. Frontend

In a separate terminal:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Open `http://localhost:5173`. The dashboard shows the live backend
connection status.

## Verification

```powershell
cd backend
mvn test
```

## Troubleshooting

- **Backend won't start (Access denied for user root):** set `DB_PASSWORD`
  to your MySQL root password before running Maven.
- **Backend won't start (Unknown database):** run `database/init.sql` first.
- **npm is not recognized:** use `npm.cmd` instead of `npm` on this machine.
- **Frontend shows Backend: offline:** confirm the backend is running on
  port 8080.
