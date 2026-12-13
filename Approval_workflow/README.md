# Approval Workflow REST API (Spring Boot + MongoDB)

Java FSD Exercise 03. People make requests, approvers approve or reject them. No login: this is the plain version.
The version with JWT login is in [`../Approval_workflow_JWT`](../Approval_workflow_JWT).

- Spring Boot 2.7, Java 8 or newer, Maven
- MongoDB, two collections: **`users`** and **`requests`**

## Run

1. Start MongoDB (default `mongodb://localhost:27017`) or set `MONGODB_URI`.
2. `mvn test` needs no MongoDB server.
3. `mvn spring-boot:run`: port **8082**, database `approval_workflow`. The first start adds three users:
   Priya (ADMIN), Ravi (APPROVER) and Asha (USER).

## The rules

- A request is created `PENDING` and is decided once: `APPROVED` or `REJECTED`.
- Only an `APPROVER` or `ADMIN` can decide. An `APPROVER` cannot decide their own request; an `ADMIN` can.
- Rejecting needs a comment.
- Deciding twice returns `409`. The decision is one guarded MongoDB `findAndModify` that only matches while the
  status is still `PENDING`, so two approvers acting at the same moment cannot both win.

## Endpoints

| Method | Path | What it does |
|---|---|---|
| POST | `/api/users` | create a user `{name, email, role?}` (role defaults to USER) |
| GET | `/api/users`, `/api/users/{id}` | list, or get one |
| POST | `/api/requests` | create `{title, description?, amount?, requestedBy}` where `requestedBy` is a user id |
| GET | `/api/requests?status=&userId=` | list, newest first, both filters optional |
| GET | `/api/requests/{id}` | get one |
| PUT, PATCH or POST | `/api/requests/{id}/approve` | `{approverId, comment?}` |
| PUT, PATCH or POST | `/api/requests/{id}/reject` | `{approverId, comment}` |

Every response uses the same envelope: `success`, `message`, `data`, `timestamp`.
Status codes: 201 created, 400 validation, 403 not allowed, 404 not found, 409 already decided or duplicate e-mail.

## Try it

```bash
curl -s localhost:8082/api/users                      # copy the ids
curl -s -X POST localhost:8082/api/requests -H "Content-Type: application/json" \
  -d '{"title":"Laptop","description":"New dev laptop","amount":85000,"requestedBy":"<asha id>"}'
curl -s -X PUT localhost:8082/api/requests/<request id>/approve -H "Content-Type: application/json" \
  -d '{"approverId":"<ravi id>","comment":"Within budget"}'
```
