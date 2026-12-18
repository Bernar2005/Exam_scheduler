# Exam Revision Scheduler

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

## Standalone browser scheduler

The root `index.html` is a lightweight browser app for organizing subjects and topics, rating confidence from 1–5, and finding topics rated 1–2 in **Needs attention**. Plan study sessions with a date, duration, and optional note, then mark them complete to track study time.

Open `index.html` in a modern browser to use it; no installation or build step is required. Its data is saved in that browser's local storage and is not synced to other devices.
