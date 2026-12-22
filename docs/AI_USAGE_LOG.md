# AI Usage Log

This log is maintained throughout the project. It records which AI tools
assisted, what they produced, any defects found and how those were verified.

## Tools used

- **Codex:** implementation, project scaffolding, testing and debugging.
- **ChatGPT:** architecture direction, requirements review, milestone planning.
- **DeepSeek:** independent design review and plan comparison.

## Milestone 1

| Module | AI assistance | Defects found / notes | Verification |
| --- | --- | --- | --- |
| Project scaffolding | Codex generated backend/frontend skeletons | None yet | Static review; builds pending on user machine |
| Design planning | ChatGPT and DeepSeek proposed schema, roles, state machine | Plans disagreed on JWT vs sessions; sessions chosen | Reviewed against rubric and topic bank |

Items marked "pending" are filled in once local builds and tests run.

## Milestone 2

| Module | AI assistance | Defects found / notes | Verification |
| --- | --- | --- | --- |
| Draw.io diagrams | Codex generated the six `.drawio` files from the agreed design | Layouts need a visual pass in draw.io | XML validated; visual review pending |

## Milestone 3

| Module | AI assistance | Defects found / notes | Verification |
| --- | --- | --- | --- |
| Authentication backend | Codex generated Spring Security config, auth endpoints, entity and seeder | None yet | Static review; local build pending |
| Authentication frontend | Codex generated login/register views, auth store and router guard | None yet | JavaScript syntax checked; visual check pending |


## Milestone 4

| Module | AI assistance | Defects found / notes | Verification |
| --- | --- | --- | --- |
| Projects and membership | Codex generated entities, repositories, permission checks, controllers and Vue views | None yet | JavaScript syntax checked; Java reviewed; local build pending |


## Milestone 5

| Module | AI assistance | Defects found / notes | Verification |
| --- | --- | --- | --- |
| Tasks and Kanban | Codex generated task entity, service permission checks, controller and board component | None yet | JavaScript syntax checked; Java reviewed; local build pending |


## Project enhancements

| Module | AI assistance | Defects found / notes | Verification |
| --- | --- | --- | --- |
| Soft delete, project edit, progress bar | Codex generated backend endpoints and Vue changes | A stray character was accidentally written to a test file and was removed | JavaScript syntax checked; scan for stray characters clean |


## Milestone 6

| Module | AI assistance | Defects found / notes | Verification |
| --- | --- | --- | --- |
| Documents and feedback | Codex generated entities, services, controllers and Vue panels | None yet | JavaScript syntax checked; Java reviewed; local build pending |


## Milestone 7

| Module | AI assistance | Defects found / notes | Verification |
| --- | --- | --- | --- |
| Analytics charts | Codex generated the stats endpoint and ECharts panel | None yet | JavaScript syntax checked; Java reviewed; local build pending |
