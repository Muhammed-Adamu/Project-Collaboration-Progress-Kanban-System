# Project Specification

## Objectives

Build a web application that lets software project teams coordinate
members, manage tasks with a Kanban workflow, track progress, archive
project documents and receive faculty advisor feedback.

## Intended users and roles

Each role is scoped to a project, not global:

- **Team Leader** creates and manages projects, manages members and roles,
  and creates, assigns and deletes tasks.
- **Member** updates the status of tasks assigned to them and uploads
  documents.
- **Faculty Advisor** views advised projects, downloads documents and
  leaves feedback comments.

## Functional requirements

- User registration, login and profile management.
- Project creation and member/role management.
- Task cards with assignee, start date and due date.
- Kanban flow: To Do -> In Progress -> Completed.
- Automatic Overdue flagging of incomplete tasks past their due date.
- Project document upload and download.
- Advisor feedback comments.
- Progress charts: completion rate, status distribution, workload per member.

## Non-functional requirements

- Reproducible setup via README and SQL script.
- Role-based access control enforced in the backend.
- Clean exception handling and meaningful error messages.
- A professional, responsive SaaS-style interface.

## Scope and non-goals

In scope: Kanban workflow, document archiving, feedback, charts.

Not in scope: real-time co-editing, online document preview, chat and
notifications, Gantt charts.

## Status

Milestone 1 foundation and Milestone 2 design package are complete.
Milestone 3 (authentication) is in progress: registration, login, logout and
the current-user endpoint are implemented with Spring Security sessions.
Project and task features follow.

## Pending decisions

- Exact authentication flow (session-based recommended; JWT optional).
- Final ER diagram to be reviewed at the Day 2 design review.
