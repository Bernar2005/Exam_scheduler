# Deploying Exam Scheduler

This project can be built as a container image and deployed to any hosting service that accepts Docker images.

## Required production settings

Set these as secret environment variables in the hosting dashboard; do not commit them or bake them into the image:

- `DB_URL`: Neon JDBC URL in the form `jdbc:postgresql://<host>/<database>?sslmode=require`
- `DB_USERNAME`: Neon database role
- `DB_PASSWORD`: password for that role
- `DB_DRIVER`: `org.postgresql.Driver`
- `DB_DIALECT`: `postgresql`
- `PORT`: provided by the hosting service when it requires a dynamic listener port; otherwise the container defaults to `8080`

Initialize the Neon database with `src/main/resources/db/schema-postgres.sql` before starting the application. Keep the Neon compute awake/available and allow the hosting service's outbound connections to reach it.

## Build and run locally with Docker

From the project directory:

```powershell
docker build -t exam-scheduler .
docker run --rm -p 8080:8080 `
  -e DB_URL="jdbc:postgresql://<host>/<database>?sslmode=require" `
  -e DB_USERNAME="<database-role>" `
  -e DB_PASSWORD="<database-password>" `
  -e DB_DRIVER="org.postgresql.Driver" `
  -e DB_DIALECT="postgresql" `
  exam-scheduler
```

Do not paste real database credentials into a shared terminal recording or commit them to source control.

## Verify the deployment

The container deploys the WAR at the root context. Its API base URL is:

```text
https://<your-host>/api/v1
```

For a local container, use `http://localhost:8080/api/v1/`. The entry-point request should return the API name and route list. Then use the authentication flow in `API_THUNDER_CLIENT.md`; keep the `EXAM_API_SESSION` cookie and obtain a fresh CSRF token after login.

The OpenAPI contract is in `openapi.yaml`. Update its `servers` URL to the assigned production host after deployment.

A hosted URL is only available after a Docker-capable hosting service has built and started the image. The database settings are injected at run time, so they are not exposed in the image.

The API uses an HTTP-only signed `EXAM_API_SESSION` cookie, which works across
container instances. The CSRF token is bound to this cookie and rotates on login.
Sessions expire after eight hours. The signing key is generated securely and stored in the PostgreSQL table
`api_session_signing_key`. The database role needs permission to create this
table on first use. Treat database backups as sensitive.
The JSP interface continues to use Tomcat sessions.
