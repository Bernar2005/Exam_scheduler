# Exam Revision Scheduler — Tasks 5 and 7

## Task 5 — API documentation

The [OpenAPI 3.0 contract](https://examscheduler-ten.vercel.app/openapi.yaml)
documents 21 operations across 12 paths. The source is [openapi.yaml](openapi.yaml).
Import it into Swagger Editor or an OpenAPI-compatible client. The
[Thunder Client guide](API_THUNDER_CLIENT.md) explains the login flow.

Production base URL: https://examscheduler-ten.vercel.app/api/v1

| Method | Path | Access and input |
| --- | --- | --- |
| GET | / | Public API information |
| GET | /auth/csrf | Public; retain cookie and token |
| POST | /auth/login | CSRF header; JSON email and password |
| GET | /auth/me | Signed-in session |
| POST | /auth/logout | Session and CSRF header |
| GET, POST | /subjects | Session; POST takes subjectName and CSRF |
| GET, PUT, DELETE | /subjects/{id} | Session; positive ID; writes require CSRF; PUT takes subjectName |
| GET, POST | /topics | Session; POST takes subjectId, topicName, estimatedTime and CSRF |
| GET, PUT, DELETE | /topics/{id} | Session; positive ID; PUT uses the same fields; writes require CSRF |
| GET, POST | /sessions | Session; POST takes topicId, scheduledDate, scheduledTime, duration, optional status and CSRF |
| GET, PUT, DELETE | /sessions/{id} | Session; positive ID; PUT uses the same fields; writes require CSRF |
| GET | /progress | Signed-in session |

Keep the EXAM_API_SESSION cookie. Send X-CSRF-Token on writes. Fetch a fresh
token after login because login rotates the session. Dates use YYYY-MM-DD,
times use HH:mm, and durations are in minutes. Session status is planned or
completed.

Example POST /subjects body

~~~json
{"subjectName":"Biology"}
~~~

Example 201 response

~~~json
{"subjectId":1,"subjectName":"Biology"}
~~~

Successful reads and updates return 200, creations return 201, and deletions
and logout return 204. Errors include 400 for invalid input, 401 for missing
authentication or invalid credentials, 403 for invalid CSRF, 404 for missing
or inaccessible records, 405 for unsupported methods, and 500 for server errors.
The OpenAPI file includes request schemas, response schemas, examples and
per-operation status codes.

## Task 7 — Deployment and verification

The Java web application is packaged as a WAR and served by Tomcat in a
Vercel container. PostgreSQL is hosted by Neon. Vercel uses the project
environment variables DB_URL, DB_USERNAME, DB_PASSWORD, DB_DRIVER and
DB_DIALECT. The database schema is in
src/main/resources/db/schema-postgres.sql. API sessions use a signed cookie
and a key initialized in PostgreSQL so containers can verify the same session.

Production API: https://examscheduler-ten.vercel.app/api/v1/

Production documentation: https://examscheduler-ten.vercel.app/openapi.yaml

Verification on 2026-12-18

| Check | Result |
| --- | --- |
| API entry point | 200 |
| CSRF endpoint and session cookie | 200; token returned and stable across requests |
| Anonymous profile | 401 unauthorized |
| Login with a nonexistent test account | 401 invalid_credentials after database lookup |
| Login without CSRF | 403 csrf_invalid |
| OpenAPI file | 200 |

These checks verify the public deployment, database lookup and security
responses. A successful account login and authenticated CRUD were not tested
in this verification. Use a registered test account with the Thunder Client
guide to demonstrate those operations.

To repeat the public checks

~~~powershell
.scripts-smoke.ps1 -BaseUrl 'https://examscheduler-ten.vercel.app/api/v1'
~~~

The script also supports SMOKE_EMAIL and SMOKE_PASSWORD environment variables
for a read-only authenticated check. Keep these values private.
