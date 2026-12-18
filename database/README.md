# Database Setup

The application uses MySQL 8 and a single database named `kanban_system`.

## 1. Create the database and schema

Open MySQL Workbench, connect to your local MySQL instance, and run
`init.sql`, then `schema.sql`. Alternatively, from a terminal:

```powershell
Get-Content init.sql, schema.sql | & 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe' -u root -p
```

`init.sql` creates the `kanban_system` database. `schema.sql` currently
creates the `users` table; the remaining business tables are added as their
entities are implemented in later milestones.

## 2. Configure the backend connection

The backend reads these environment variables (see `../.env.example`):

| Variable | Default | Purpose |
| --- | --- | --- |
| `DB_HOST` | `localhost` | MySQL host |
| `DB_PORT` | `3306` | MySQL port |
| `DB_NAME` | `kanban_system` | Database name |
| `DB_USERNAME` | `root` | Database user |
| `DB_PASSWORD` | *(empty)* | Database password |

Set `DB_PASSWORD` before starting the backend.
