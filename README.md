# Java FSD Exercise

All practical exercises of the Java Full Stack Development training, one folder per exercise. `.gitignore` is at the
root of the repository and keeps `target/`, `out/`, `.idea/` and `.vscode/` out of Git.

| Folder | Exercise | Stack | Run |
|---|---|---|---|
| [`User_management/`](User_management) | Exercise 01: User Management REST API (with `User-Management-Guide.html`) | Spring Boot 2.7, MongoDB | `mvn spring-boot:run` (port 8080) |
| [`Employee_management/`](Employee_management) | Employee Management REST API | Spring Boot 2.7, MongoDB | `mvn spring-boot:run` (port 8081) |
| [`Approval_workflow/`](Approval_workflow) | Exercise 03: Approval Workflow REST API (users and requests collections) | Spring Boot 2.7, MongoDB | `mvn spring-boot:run` (port 8082) |
| [`Approval_workflow_JWT/`](Approval_workflow_JWT) | Exercise 05: Approval Workflow with JWT (register, login with HttpOnly cookie, profile, logout) | Spring Boot 2.7, Spring Security, MongoDB | `mvn spring-boot:run` (port 8083) |
| [`OOPs_exercise/`](OOPs_exercise) | OOPs: bank account (abstraction, inheritance, polymorphism, encapsulation) with JUnit | Java 8+, Maven | `mvn test`, `mvn package` |
| [`stage-02-mongodb-crud-aggregation-indexing/`](stage-02-mongodb-crud-aggregation-indexing) | Stage 2 MongoDB lab and practice answers | MongoDB | see its README |
| [`1 Material/`](1%20Material) | Course handouts (Java, MongoDB, Git/GitHub) | PDF | |

## MongoDB

The four Spring Boot projects read the connection string from the `MONGODB_URI` environment variable and default to a
local server (`mongodb://localhost:27017/<database>`). Their unit tests use mocks, so `mvn test` works without MongoDB.

| Project | Default database |
|---|---|
| `User_management` | `user_management` |
| `Employee_management` | `employee_management` |
| `Approval_workflow` | `approval_workflow` |
| `Approval_workflow_JWT` | `approval_workflow_jwt` |
