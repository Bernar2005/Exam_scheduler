# Swagger API Explorer

Open /docs/index.html on the hosted application or your local Tomcat context. Select POST /auth/login, choose Try it out, enter your registered account credentials, and select Execute. Then use GET /auth/me to verify the session. Swagger automatically fetches the CSRF token for write requests and retains the session cookie in your browser. Changes affect real account data.

# Exam Scheduler API (Thunder Client)

Base URL for the current Tomcat deployment:

```text
http://localhost:8080/Exam_Schedule-1.0-SNAPSHOT/api/v1
```

The API uses the app's session login. Keep the `EXAM_API_SESSION` cookie between requests. Mutating requests also require the CSRF header.

## Sign in

1. `GET {{baseUrl}}/auth/csrf`
2. Copy `csrfToken` from the JSON response.
3. `POST {{baseUrl}}/auth/login`, with `Content-Type: application/json`, header `X-CSRF-Token: <token>`, and body:

   ```json
   { "email": "your registered email", "password": "your password" }
   ```

4. After login, call `GET {{baseUrl}}/auth/csrf` again. Login rotates the CSRF token. Keep the returned `EXAM_API_SESSION` cookie and use this new token as `X-CSRF-Token` for POST, PUT, and DELETE requests.

Thunder Client should retain cookies for requests to the same host. If it does not, copy the `EXAM_API_SESSION` response cookie into a `Cookie` request header. Use the Headers tab to set X-CSRF-Token to the token string only. Leave Auth set to None.

## Routes

| Method | Route | Body |
| --- | --- | --- |
| GET | `/auth/me` | — |
| POST | `/auth/logout` | — |
| GET, POST | `/subjects` | `{"subjectName":"Biology"}` |
| GET, PUT, DELETE | `/subjects/{id}` | PUT: `{"subjectName":"Chemistry"}` |
| GET, POST | `/topics` | `{"subjectId":1,"topicName":"Cell structure","estimatedTime":60}` |
| GET, PUT, DELETE | `/topics/{id}` | PUT uses the same fields as POST |
| GET, POST | `/sessions` | `{"topicId":1,"scheduledDate":"2026-12-20","scheduledTime":"09:00","duration":60,"status":"planned"}` |
| GET, PUT, DELETE | `/sessions/{id}` | PUT uses the same fields as POST |
| GET | `/progress` | — |

Create requests return `201 Created` and the created record. Reads and updates return `200 OK`; successful deletes and logout return `204 No Content`. Validation errors return `400`, missing or other users' records return `404`, unauthenticated requests return `401`, and missing/invalid CSRF tokens return `403` with a JSON error.

IDs in examples are placeholders: use IDs returned by your own create requests. Records are always scoped to the signed-in user.
