# Environment Report

Generated 2026-12-18.

## Detected versions

| Tool | Version / location | Notes |
| --- | --- | --- |
| Java (PATH) | 26.0.2.1 (Oracle) | Not used; too new for Spring Boot 3.x tooling comfort |
| Java (Maven) | 17.0.20.1 (Adoptium), `C:\Users\muham\dev\jdk-17` | Chosen project target |
| Maven | 3.9.16 | Runs on JDK 17 |
| Node.js | 26.7.0 | Fine for Vite/Vue |
| npm | 12.2.3 | Must be invoked as `npm.cmd` |
| Git | 2.55.0 | Identity configured |
| MySQL | 8.0, service `MySQL80` running | Client at `C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe` |
| GitHub CLI | 2.102.0 | Token invalid; re-auth required |

## Compatibility notes

- The agent sandbox has no outbound access to Maven Central or the npm
  registry, so builds must run on the user machine (which has internet).
- A legacy Spring Boot 2.7.18 cache exists in `.m2` but is not used; the
  project targets Spring Boot 3.3.5.
