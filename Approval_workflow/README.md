# Approval Workflow REST API (Spring Boot + MongoDB)

Java FSD Exercise 03. A request is created as a **DRAFT**, **submitted** to a reviewer, then **approved** or **rejected**,
**closed** and finally **archived**. If a reviewer is too slow, a background job marks the request **ESCALATED**.
The data model is the one from the Stage 2 lab: `users`, `requests` (SLA, decision and history embedded), `audit_logs`,
`workflow_config` and `counters`.

Spring Boot 2.7.18, Java 8+, Spring Data MongoDB, Bean Validation.

## Run

1. Start MongoDB (default `mongodb://localhost:27017`) or set `MONGODB_URI` to an Atlas connection string.
2. `mvn test` (needs no MongoDB server)
3. `mvn spring-boot:run`: port **8082**, database `approval_workflow_api`. On first start it seeds the 7 users of the
   Stage 2 sample data and the workflow settings (limit: 1 active request per user; SLA hours CRITICAL 8, HIGH 24,
   MEDIUM 48, LOW 72).

## Who is calling? (JWT login)

Every call except `POST /api/auth/login` needs `Authorization: Bearer <token>`. Log in with an e-mail and password,
get a signed JWT (valid 60 minutes), and send it on each request. The server reads the user id from the token and
reloads that user, so a deactivated account stops working at once.

All seeded users have the **demo password `Welcome@123`** (stored as a BCrypt hash). That is for learning only.
Passwords are never returned by the API. Set your own signing key with the `JWT_SECRET` environment variable
(at least 32 characters); the default in `application.properties` is for development only.

| User | Role | Notes |
|---|---|---|
| Priya Sharma (`admin@approvalflow.test`) | ADMIN | can decide any request, close, archive, change settings, read audit logs |
| Ravi Kumar, Meena Iyer | REVIEWER | decide the requests assigned to them |
| Asha Nair, Karthik Raj, Divya Menon | USER | create, edit, submit and close their own requests |
| Suresh Babu | USER (deactivated) | login returns 403 |

An illustrated explanation of how JWT works in this API (open in a browser, no server needed): [docs/JWT-Explained.html](docs/JWT-Explained.html).

## Endpoints

| Method | Path | Who | What it does |
|---|---|---|---|
| POST | `/api/requests` | USER | create a DRAFT; the number `REQ-2026-000001` comes from an atomic counter |
| GET | `/api/requests?status=&category=&priority=&page=&size=` | all | paged list; a USER sees own, a REVIEWER sees assigned, an ADMIN sees all |
| GET | `/api/requests/{requestNo}` | owner, assigned reviewer, ADMIN | one request with SLA, decision and history |
| PUT | `/api/requests/{requestNo}` | owner | edit while DRAFT |
| DELETE | `/api/requests/{requestNo}` | owner | soft-delete a DRAFT |
| POST | `/api/requests/{requestNo}/submit` | owner | DRAFT to PENDING, picks the reviewer with the fewest open requests, sets the SLA deadline |
| POST | `/api/requests/{requestNo}/approve` | assigned reviewer, ADMIN | PENDING or ESCALATED to APPROVED |
| POST | `/api/requests/{requestNo}/reject` | assigned reviewer, ADMIN | to REJECTED; body `{"reason": "..."}` is required |
| POST | `/api/requests/{requestNo}/close` | owner, ADMIN | APPROVED or REJECTED to CLOSED |
| POST | `/api/requests/{requestNo}/archive` | ADMIN | CLOSED to archived |
| GET | `/api/dashboard/stats` | all | counts per status and SLA breaches, scoped by role (aggregation) |
| GET / PUT | `/api/config` | all / ADMIN | workflow settings |
| GET | `/api/audit-logs?entityId=REQ-2026-000001` | ADMIN | the audit trail of one request |
| POST | `/api/admin/jobs/escalate` | ADMIN | run the SLA escalation check now (it also runs every 5 minutes) |
| POST | `/api/auth/login` | public | e-mail + password, returns the token |
| GET | `/api/users`, `/api/users/{id}` | any logged-in user | seeded users |

Errors use the same envelope as the success responses (`success`, `message`, `data`, `timestamp`):
400 validation, 401 missing, invalid or expired token (or wrong password), 403 not allowed, 404 not found, 409 workflow rule (wrong status, limit reached).

## Try it

```bash
login() { curl -s -X POST localhost:8082/api/auth/login -H "Content-Type: application/json" \
  -d "{\"email\":\"$1\",\"password\":\"Welcome@123\"}" | python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["accessToken"])'; }

ASHA=$(login asha@approvalflow.test)           # USER
PRIYA=$(login admin@approvalflow.test)          # ADMIN

curl -s -X POST localhost:8082/api/requests -H "Authorization: Bearer $ASHA" -H "Content-Type: application/json" \
  -d '{"title":"Design tool licences","description":"Renew 12 seats","category":"IT","priority":"HIGH"}'

curl -s -X POST localhost:8082/api/requests/REQ-2026-000001/submit -H "Authorization: Bearer $ASHA"
# a second submit while the first is open fails with 409: the limit is 1 active request per user

curl -s -X POST localhost:8082/api/requests/REQ-2026-000001/approve -H "Authorization: Bearer $PRIYA" \
  -H "Content-Type: application/json" -d '{"reason":"Within budget"}'
```

## How the MongoDB rules work

- **Guarded update.** Each state change is one `findAndModify` whose filter holds all the rules (owner, current status,
  not deleted) and whose update holds all the changes. If nothing matches, a rule failed, and the service reads the
  document once to say which one (404, 403 or 409). There is no read-then-write gap.
- **Active-request limit.** `submit` reserves a slot with `activeRequestCount < max` and `$inc` in the same operation,
  moves the request, and gives the slot back if the move fails (compensation). Approve or reject releases the slot.
- **Request numbers.** `counters` holds `requestNo-<year>`; `$inc` with upsert gives unique, ordered numbers.
- **Embedded history.** Status changes are `$push`ed into the request in the same update as the status itself.
- **Indexes** (created at startup): unique `requestNo` and `email`; `my_requests`, `reviewer_queue`, `sla_scan`
  on `requests`; `entity_trail` on `audit_logs`.
- **Time** always comes from one injected `Clock` on the server, never from the client.

## Not included yet

Refresh tokens, logout/token revocation, password change and reset, login rate limiting, Swagger UI, and the auto-close and auto-archive jobs (the settings for them
exist in `workflow_config`).
