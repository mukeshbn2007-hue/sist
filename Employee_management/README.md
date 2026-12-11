# Employee Management (Spring Boot + MongoDB)

REST API for managing employees. Spring Boot 2.7.18, Java 8+, Spring Data MongoDB, Bean Validation.

## Run

1. Start MongoDB (default `mongodb://localhost:27017`) or set `MONGODB_URI` to a MongoDB Atlas connection string.
2. `mvn test` (needs no MongoDB server)
3. `mvn spring-boot:run` (starts on port **8081**, database `employee_management`, seeds 5 sample employees)

## Endpoints (`/api/employees`)

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/employees` | Create an employee (201; 409 if code or email exists; 400 if invalid) |
| GET | `/api/employees` | List all employees |
| GET | `/api/employees/{id}` | Get one (404 if not found) |
| PUT | `/api/employees/{id}` | Update |
| PATCH | `/api/employees/{id}/status?status=ACTIVE\|ON_LEAVE\|INACTIVE` | Change employment status |
| DELETE | `/api/employees/{id}` | Delete |
| GET | `/api/employees/search?q=text` | Case-insensitive search by name, email, code or department |
| GET | `/api/employees/department/{name}` | Employees of a department |
| GET | `/api/employees/stats/departments` | Headcount, average and total salary per department (MongoDB aggregation) |

## MongoDB design

- Collection `employees`; ids are ObjectId strings.
- Unique indexes on `employeeCode` and `email`, normal index on `department` (created at startup by `spring.data.mongodb.auto-index-creation=true`).
- Employee code is stored upper-case and e-mail lower-case so duplicates cannot differ only by case.

## Sample request

```json
{
  "employeeCode": "EMP006",
  "firstName": "Sana",
  "lastName": "Khan",
  "email": "sana.khan@timefsd.com",
  "phone": "+91-9000000006",
  "department": "Engineering",
  "designation": "Developer",
  "salary": 900000,
  "dateOfJoining": "2024-07-01"
}
```
