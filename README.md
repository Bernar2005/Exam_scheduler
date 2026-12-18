# Exam_scheduler

[Live Swagger API documentation](https://examscheduler-ten.vercel.app/docs/index.html) | [API reference](API_DOCUMENTATION.md) | [OpenAPI specification](openapi.yaml)

Full-stack Java web app for planning revision sessions, tracking progress, and analyzing study habits.

## Stack
- Backend: Java Servlets + JDBC
- Frontend: JSP + JSTL + responsive CSS
- Database: MySQL or PostgreSQL
- Build: Maven WAR (`jakarta.servlet` on Tomcat 10+)

## Features
- Authentication: register/login/logout, session-based access control, role support (`student` / `admin`)
- Security hardening: PBKDF2 password hashing, CSRF protection for state-changing requests, no-cache headers on authenticated routes, and session renewal after login
- Subject & Topic management: full CRUD
- Session scheduling: date/time/duration, planned/completed workflow
- Calendar view: month grid with session badges
- Progress tracking: per-subject completion percentages with progress bars
- Analytics dashboard:
  - upcoming sessions
  - weekly studied minutes chart
  - weak areas (low completion topics)
  - streak and consistency badges
- Localization-ready UI with English/Spanish bundles

## MVC Structure
- Models: `src/main/java/org/example/exam_schedule/model`
- DAOs (JDBC): `src/main/java/org/example/exam_schedule/dao`
- Services: `src/main/java/org/example/exam_schedule/service`
- Controllers (Servlets): `src/main/java/org/example/exam_schedule/web/servlet`
- Filters: `src/main/java/org/example/exam_schedule/web/filter`
- Views (JSP): `src/main/webapp/WEB-INF/views`

## Database Setup

The application reads database credentials from runtime environment variables; do not put secrets in source files. Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. For Neon, use a PostgreSQL JDBC URL such as `jdbc:postgresql://<host>/<database>?sslmode=require`, and set `DB_DRIVER=org.postgresql.Driver` and `DB_DIALECT=postgresql`.

Initialize the database using `src/main/resources/db/schema-postgres.sql`. For local Windows setup, see `ENVIRONMENT_SETUP.md`. The example `database.properties` contains only non-secret driver and dialect settings.

## Build
```bash
mvnw.cmd -DskipTests package
```

WAR output:
`target/Exam_Schedule-1.0-SNAPSHOT.war`

Deploy to Tomcat and open:
`http://localhost:8080/Exam_Schedule-1.0-SNAPSHOT/`

## API documentation and production verification

The complete OpenAPI 3 contract is available in [openapi.yaml](openapi.yaml).
The deployed application also serves it at `/openapi.yaml`. Import the file into
Swagger Editor or an OpenAPI-compatible client. For hosted usage choose the
`/api/v1` server and retain the session cookie and CSRF token as described in
[the Thunder Client guide](API_THUNDER_CLIENT.md).

Vercel builds the application using `Dockerfile.vercel`. Configure the
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DB_DRIVER` and `DB_DIALECT`
environment variables in the project settings. The Neon database must have
the schema from `src/main/resources/db/schema-postgres.sql`.

To verify a deployed API, run

```powershell
.\scripts-smoke.ps1 -BaseUrl 'https://YOUR-HOST/api/v1'
```

For a read-only authenticated check, set `SMOKE_EMAIL` and
`SMOKE_PASSWORD` in the current environment before running the script.
Never commit credentials. The check verifies login and database-backed reads.
