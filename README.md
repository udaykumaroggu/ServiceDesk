# ServiceDesk — IT Support Ticket Management API

A structured Spring Boot backend that enables a small IT help desk to receive, manage, assign and resolve technical support tickets. The project demonstrates controller, service, repository, DTO and domain/model layers, dependency injection, externalized configuration, validation, centralized exception handling and RESTful endpoints.

## Technology stack

- Java 17 or later
- Spring Boot 3.4.5
- Spring Web / Spring MVC
- Spring Data JPA and Hibernate
- Jakarta Bean Validation
- H2 embedded relational database
- Maven
- JUnit 5 and Spring Boot MockMvc for tests

H2 is embedded in the application: there is no separate MySQL installation or database setup. The local file database persists when the server stops.

## 1. How to run on Windows in VS Code

Extract the ZIP and open the **ServiceDesk** folder (the folder with `pom.xml`).

Check Java and Maven in the VS Code PowerShell terminal:

```powershell
java -version
mvn -version
```

Use JDK 17 or later. Maven must be installed and needs internet access for the initial dependency download.

Start the backend:

```powershell
mvn spring-boot:run
```

When the Spring Boot server has started, open these URLs:

- **http://127.0.0.1:8080/** — application information
- **http://127.0.0.1:8080/api/health** — process health response
- **http://127.0.0.1:8080/api/tickets** — ticket list and pagination
- **http://127.0.0.1:8080/api/tickets/summary** — ticket statistics

You can also double-click `run.bat`. It checks for Maven in PATH or in the previously suggested Maven 3.9.9 folder under your user profile.

### If Maven is not recognized

If you downloaded Maven earlier to `%USERPROFILE%\maven\apache-maven-3.9.9`, you can start directly:

```powershell
& "$env:USERPROFILE\maven\apache-maven-3.9.9\bin\mvn.cmd" spring-boot:run
```

Otherwise, install Apache Maven from its official download page at https://maven.apache.org/download.cgi and add its bin folder to your PATH. Restart VS Code after updating PATH.

### Build an executable JAR

```powershell
mvn clean package
java -jar target/servicedesk.jar
```

This ZIP contains the entire source project and build configuration, not a pre-built JAR. The Maven command creates the executable JAR on your machine and runs the included tests.

## 2. First-start demonstration data

By default, five fictional sample tickets are inserted when the database is empty.

| Ticket status | Count |
|---|---:|
| OPEN | 2 |
| IN_PROGRESS | 1 |
| RESOLVED | 1 |
| CLOSED | 1 |
| Total | 5 |

A summary response looks like:

```json
{
  "total": 5,
  "open": 2,
  "inProgress": 1,
  "resolved": 1,
  "closed": 1
}
```

## 3. Project structure

```text
ServiceDesk/
├── pom.xml
├── run.bat
├── README.md
├── .gitignore
├── docs/
│   ├── PROJECT_REPORT.md
│   ├── ServiceDesk.postman_collection.json
│   ├── requests.http
│   ├── smoke-test.ps1
│   └── VALIDATION.md
└── src/
    ├── main/
    │   ├── java/com/servicedesk/
    │   │   ├── ServiceDeskApplication.java
    │   │   ├── controller/
    │   │   │   ├── HomeController.java
    │   │   │   └── TicketController.java
    │   │   ├── service/TicketService.java
    │   │   ├── repository/
    │   │   │   ├── TicketRepository.java
    │   │   │   └── TicketSpecifications.java
    │   │   ├── model/
    │   │   │   ├── Ticket.java
    │   │   │   ├── TicketStatus.java
    │   │   │   ├── TicketCategory.java
    │   │   │   └── TicketPriority.java
    │   │   ├── dto/
    │   │   │   ├── TicketRequest.java
    │   │   │   ├── TicketResponse.java
    │   │   │   ├── AssignmentRequest.java
    │   │   │   ├── StatusRequest.java
    │   │   │   ├── PageResponse.java
    │   │   │   ├── TicketSummary.java
    │   │   │   └── ApiError.java
    │   │   ├── exception/
    │   │   └── config/DemoDataConfig.java
    │   └── resources/application.yml
    └── test/java/com/servicedesk/
        ├── TicketDomainTest.java
        └── TicketApiIntegrationTest.java
```

## 4. Layered architecture

```
HTTP request (browser / Postman / client)
                  |
                  v
Controller -> validate Request DTO
                  |
                  v
Service -> transactions, orchestration
                  |
                  v
Domain/model -> entity and ticket lifecycle rules
                  |
                  v
Repository -> Spring Data JPA / Criteria specifications
                  |
                  v
H2 database

GlobalExceptionHandler -> consistent JSON errors across controllers
```

- Controller: receives HTTP requests, validates input and returns responses.
- Service: orchestrates use cases and transactional database operations.
- Repository: abstracts persistence, query filtering, pagination and status aggregation.
- Domain: models ticket data, categories, priorities and valid lifecycle transitions.
- DTOs: separate incoming/outgoing JSON from the JPA entity.
- Configuration: application.yml externalizes database settings, port and demo-data options.
- Dependency injection: constructor injection wires the controller to the service and service to the repository.

## 5. REST API endpoints

| HTTP method | Endpoint | Response | Purpose |
|---|---|---|---|
| GET | / | 200 | Application information |
| GET | /api/health | 200 | Process liveness |
| GET | /api/tickets | 200 | Paginated ticket list |
| GET | /api/tickets/{id} | 200 | Retrieve one ticket |
| POST | /api/tickets | 201 | Create an OPEN ticket |
| PUT | /api/tickets/{id} | 200 | Update editable ticket details |
| PATCH | /api/tickets/{id}/assign | 200 | Assign agent email |
| PATCH | /api/tickets/{id}/status | 200 | Change ticket status |
| DELETE | /api/tickets/{id} | 204 | Delete an OPEN ticket |
| GET | /api/tickets/summary | 200 | Aggregate ticket counts |

### Filter and paginate

```text
GET /api/tickets?status=OPEN&category=NETWORK&priority=HIGH&page=0&size=10
GET /api/tickets?search=VPN
```

All filters are optional and may be combined. Searches are case-insensitive across title, description and requester email, and SQL wildcard characters are treated literally. Pagination is zero-based (page 0 is the first page); size must be 1–100.

### Create a ticket

```http
POST /api/tickets
Content-Type: application/json
```

```json
{
  "title": "Cannot connect to VPN",
  "description": "The VPN client shows a timeout when attempting to connect.",
  "requesterEmail": "student@example.com",
  "category": "NETWORK",
  "priority": "HIGH"
}
```

Response: HTTP 201 with a Location header and the created ticket. The server sets its status to OPEN and adds timestamps.

### Assign an agent

```http
PATCH /api/tickets/{id}/assign
Content-Type: application/json
```

```json
{"assigneeEmail":"agent@example.com"}
```

### Update ticket status

```http
PATCH /api/tickets/{id}/status
Content-Type: application/json
```

```json
{"status":"IN_PROGRESS"}
```

### Allowed enum values

- Category: HARDWARE, SOFTWARE, NETWORK, ACCESS, OTHER
- Priority: LOW, MEDIUM, HIGH, URGENT
- Status: OPEN, IN_PROGRESS, RESOLVED, CLOSED

### Lifecycle rules

```
OPEN <----> IN_PROGRESS <----> RESOLVED ----> CLOSED
```

An agent must be assigned before work begins. Editable details and assignments can be changed only for OPEN or IN_PROGRESS tickets. An IN_PROGRESS ticket may return to OPEN; a RESOLVED ticket may reopen to IN_PROGRESS. CLOSED is terminal. Repeating the current status is an idempotent request. Only OPEN tickets may be deleted to preserve the history of other tickets.

## 6. Validation and centralized errors

Requests use Jakarta Bean Validation for required values, title/description lengths, valid email addresses and required enum values. The service checks pagination and search bounds. The domain enforces valid lifecycle operations.

Example 400 response (timestamp will vary):

```json
{
  "timestamp": "2026-01-01T00:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed.",
  "path": "/api/tickets",
  "fieldErrors": {
    "title": "Title is required",
    "requesterEmail": "Enter a valid requester email"
  }
}
```

- 400 Bad Request: invalid body, malformed JSON, invalid enum or pagination.
- 404 Not Found: ticket does not exist.
- 409 Conflict: illegal lifecycle action, database constraint conflict or concurrent update.
- 500 Internal Server Error: sanitized generic response; details are logged server-side.

## 7. Test with Postman

1. Start the Spring Boot application.
2. Open Postman and choose Import.
3. Select `docs/ServiceDesk.postman_collection.json`.
4. Run the requests in order. The collection captures new ticket IDs automatically and verifies HTTP status codes.

The included `docs/requests.http` file can also be used with the VS Code REST Client extension.

### Quick test using Powershell (no Postman required)

While the Spring Boot application is running, open a second terminal and use:

```powershell
Invoke-RestMethod http://127.0.0.1:8080/api/tickets/summary
```

For a complete safe CRUD smoke test that creates and deletes its own temporary OPEN ticket:

```powershell
.\docs\smoke-test.ps1
```

If your system blocks local scripts, read and execute the commands in the supplied script manually instead.

### Run automated tests

```powershell
mvn test
```

The integration tests use an isolated in-memory H2 database with demo seeding disabled. They cover CRUD, filters, pagination, search, lifecycle, validation and not-found responses. They do not touch the persistent demonstration database.

## 8. Configuration and database

The application starts on port 8080 and binds to localhost by default. It creates a file named `servicedesk-db.mv.db` inside the working folder. Close the application before moving or backing up this file.

| Environment variable | Default | Purpose |
|---|---|---|
| PORT | 8080 | HTTP port |
| SERVER_ADDRESS | 127.0.0.1 | Bind address |
| DB_URL | jdbc:h2:file:./servicedesk-db | H2 JDBC URL |
| DB_USERNAME | sa | H2 username |
| DB_PASSWORD | empty | Local demo password |
| APP_SEED_DEMO | true | Seed sample records when database is empty |

Example: run on a different port:

```powershell
$env:PORT = "8081"
mvn spring-boot:run
```

H2 file storage, schema auto-update and demo seeding are suitable for this educational app. A production deployment should use migration scripts, a managed database, authentication, authorization, appropriate secret management and restricted network access. The health endpoint reports the running web process, not a full database readiness check.

## 9. Demonstration for submission

1. Show the browser's application and ticket summary JSON.
2. Show the code packages: controller, service, repository, model, DTO and exception.
3. Use Postman to create a ticket, retrieve it and change its priority.
4. Assign an agent and progress through the status lifecycle.
5. Show an invalid status transition returning 409 and an invalid form body returning 400.
6. Show filtered records and the updated summary.
7. Explain how H2 stores data and how Spring dependency injection wires the application.

## 10. GitHub upload

Create an empty ServiceDesk repository and follow these commands in the project directory:

```powershell
git init
git add .
git commit -m "Build ServiceDesk Spring Boot backend"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/ServiceDesk.git
git push -u origin main
```

The GitHub repository contains the project source. GitHub Pages cannot run a Spring Boot server. A running backend requires Java hosting or your local machine.

## 11. Preparation validation

The Java 17 syntax of all production and test source files was parsed successfully, and the domain status enum was compiled and checked against all 16 possible transitions. Maven XML, YAML configuration, and all Postman JSON request bodies were validated. The environment did not provide Maven or Spring/H2 dependencies, so the full Maven build, real HTTP integration tests and application startup remain to be run locally. See `docs/VALIDATION.md`.
