# Exam Scheduler REST API

Interactive documentation: [Swagger UI](https://examscheduler-ten.vercel.app/docs/index.html)

Production API base URL: `https://examscheduler-ten.vercel.app/api/v1`

The complete [OpenAPI 3.0 specification](openapi.yaml) includes request and response schemas, parameters, and status codes. Import it into Swagger Editor, Postman, or another OpenAPI-compatible client.

## Authentication

1. Send `GET /auth/csrf` and keep the `EXAM_API_SESSION` cookie.
2. Send `POST /auth/login` with JSON containing `email` and `password`. Include the returned token in the `X-CSRF-Token` header and retain the cookie.
3. After login, call `GET /auth/csrf` again. Use the new token and cookie for POST, PUT, and DELETE requests.
4. Use `GET /auth/me` to check your session. Swagger UI handles the CSRF token automatically.

Never publish real passwords, session cookies, or database credentials.

## Endpoints

All paths below are relative to the API base URL. Resource endpoints require a signed-in session. Write requests require the CSRF header.

| Method | Path | Purpose |
| --- | --- | --- |
| GET | / | API entry-point information |
| GET | /auth/csrf | Obtain a CSRF token |
| POST | /auth/register | Register a student |
| POST | /auth/login | Sign in |
| GET | /auth/me | Get the current user |
| POST | /auth/logout | Sign out |
| GET, POST | /subjects | List or create subjects |
| GET, PUT, DELETE | /subjects/{id} | Read, update, or delete a subject |
| GET, POST | /topics | List or create topics |
| GET, PUT, DELETE | /topics/{id} | Read, update, or delete a topic |
| GET, POST | /sessions | List or create study sessions |
| GET, PUT, DELETE | /sessions/{id} | Read, update, or delete a study session |
| GET | /progress | Get progress information |

The `{id}` path parameter identifies the resource. See [openapi.yaml](openapi.yaml) for exact JSON fields and response definitions.

## Example

For `POST /auth/login`, send `Content-Type: application/json` and the CSRF header after obtaining a token.

```json
{
  "email": "student@example.com",
  "password": "Example123"
}
```

A successful login returns HTTP 200 with user information. Invalid credentials return 401. A missing or invalid CSRF token returns 403. Invalid request data can return 400.
