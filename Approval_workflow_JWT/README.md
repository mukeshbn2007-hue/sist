# Approval Workflow with JWT (Spring Boot + Spring Security + MongoDB)

Java FSD Exercise 05. The same approval workflow as [`../Approval_workflow`](../Approval_workflow), now behind a login.
Users register, log in and get a signed JWT that is stored in an **HttpOnly cookie**. An illustrated explanation of
how it works: [docs/JWT-Explained.html](docs/JWT-Explained.html) (open it in a browser).

- Spring Boot 2.7, Spring Security 5.7, jjwt 0.11.5, Java 8 or newer, Maven
- MongoDB collections: **`users`** (password stored as a BCrypt hash) and **`requests`**, plus `revoked_tokens`
  (tokens logged out before they expired; MongoDB deletes each one automatically when it would have expired)

## Run

1. Start MongoDB (default `mongodb://localhost:27017`) or set `MONGODB_URI`.
2. `mvn test` needs no MongoDB server.
3. `mvn spring-boot:run`: port **8083**, database `approval_workflow_jwt`. The first start adds three users with the
   demo password `Welcome@123`: `priya@approvalflow.test` (ADMIN), `ravi@approvalflow.test` (APPROVER),
   `asha@approvalflow.test` (USER).

Settings (environment variables): `JWT_SECRET` (32+ characters; the default is for development only),
`JWT_COOKIE_SECURE=true` when served over HTTPS, `ALLOW_ROLE_SELECTION` (see Register).

## Endpoints

| Method | Path | Who | What it does |
|---|---|---|---|
| POST | `/api/auth/register` | public | `{name, email, password, role?}`; the password is stored as a BCrypt hash |
| POST | `/api/auth/login` | public | `{email, password}` (`username` also works for the e-mail); sets the `jwt` cookie |
| GET | `/api/users/profile` | logged in | the logged-in user |
| POST | `/api/auth/logout` | anyone | clears the cookie and revokes the token |
| GET | `/api/users` | ADMIN | all users |
| POST | `/api/requests` | logged in | `{title, description?, amount?}`; the requester is the logged-in user; status `PENDING` |
| GET | `/api/requests?status=` | logged in | USER: own requests; APPROVER and ADMIN: all |
| GET | `/api/requests/{id}` | owner, APPROVER, ADMIN | one request |
| PUT, PATCH or POST | `/api/requests/{id}/approve` | APPROVER, ADMIN | optional `{comment}` |
| PUT, PATCH or POST | `/api/requests/{id}/reject` | APPROVER, ADMIN | `{comment}` is required |

Send the token either as the cookie (a browser does this by itself) or as `Authorization: Bearer <token>`
(the login response also returns it as `accessToken`).

Status codes: 401 missing, invalid, expired or logged-out token, or wrong password; 403 role or ownership does not
allow it; 409 already decided or duplicate e-mail; 400 validation.

## How the login works

- **Cookie:** `jwt`, `HttpOnly` (JavaScript cannot read it), `SameSite=Strict` (not sent with requests that start on
  another site, which is why CSRF protection can stay off for this stateless API), `Secure` when `JWT_COOKIE_SECURE=true`.
- **Token:** HS256, 60 minutes. It holds the user id (`sub`), a unique id (`jti`), the role and the name. Nothing secret.
- **Every request:** the filter checks the signature, issuer and expiry, makes sure the `jti` was not logged out, and
  loads the user from MongoDB, so a changed role or a deleted account counts immediately.
- **Logout:** the `jti` is saved in `revoked_tokens`, so the old token stops working even if someone copied it.

## Register and the role

`ALLOW_ROLE_SELECTION` defaults to `true` so the three roles can be tried without an admin. It lets anyone choose
`ADMIN` when registering. Set it to `false` for anything real: everyone who registers is then a plain `USER`.

## Try it

```bash
curl -s -c jar -X POST localhost:8083/api/auth/register -H "Content-Type: application/json" \
  -d '{"name":"Kiran","email":"kiran@example.test","password":"Welcome@123"}'
curl -s -c jar -X POST localhost:8083/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"kiran@example.test","password":"Welcome@123"}'
curl -s -b jar localhost:8083/api/users/profile
curl -s -b jar -X POST localhost:8083/api/requests -H "Content-Type: application/json" -d '{"title":"Laptop","amount":85000}'
curl -s -b jar -X POST localhost:8083/api/auth/logout
curl -s -b jar localhost:8083/api/users/profile        # 401 now

# an approver decides it
curl -s -c jar2 -X POST localhost:8083/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"ravi@approvalflow.test","password":"Welcome@123"}'
curl -s -b jar2 -X PUT localhost:8083/api/requests/<request id>/approve -H "Content-Type: application/json" -d '{"comment":"OK"}'
```

## Not included

Refresh tokens, password change and reset, login rate limiting, e-mail verification.
