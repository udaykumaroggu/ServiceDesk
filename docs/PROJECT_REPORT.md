# ServiceDesk — Structured Spring Boot Backend Project

## Introduction

ServiceDesk is a RESTful IT support ticket management application. Its purpose is to organize technical support requests, assign responsibility, track progress and generate a summary of ticket statuses. The application demonstrates a maintainable layered Spring Boot backend architecture.

## Problem statement

IT support teams receive different types of requests. Managing them manually can lead to unclear ownership, incorrect status updates and difficulty identifying pending work. A structured backend provides consistent data and controlled operations.

## Objectives

- Implement a real-world backend application with Spring Boot.
- Separate request handling, business logic, database access and domain models.
- Apply constructor-based dependency injection.
- Configure the application and embedded database externally.
- Implement RESTful CRUD, search, filtering and pagination.
- Validate request payloads and enforce business rules.
- Use centralized exception handling and consistent response formats.
- Demonstrate persistence, transactions and automated tests.

## Technologies

Java, Spring Boot, Spring Web, Spring Data JPA, Hibernate, Jakarta Bean Validation, H2, Maven, JUnit and MockMvc.

## Architecture

```text
Client -> TicketController -> TicketService -> TicketRepository -> H2
                                   |
                                   v
                            Ticket domain entity

Request DTOs -> Bean Validation
Controller exceptions -> GlobalExceptionHandler -> ApiError JSON
```

### Controller layer

TicketController uses @RestController, @RequestMapping, @GetMapping, @PostMapping, @PutMapping, @PatchMapping and @DeleteMapping. It delegates to the service and returns status codes and response DTOs. It does not contain persistence logic.

### Service layer

TicketService uses @Service and constructor injection. It coordinates create, read, update, assignment, status change, deletion, list and summary operations. Write operations use @Transactional; read operations use read-only transactions.

### Repository layer

TicketRepository extends JpaRepository and JpaSpecificationExecutor, giving access to Spring Data persistence methods. TicketSpecifications creates dynamic Criteria API predicates for status, category, priority and text search. The grouped count query supports status summaries.

### Domain/model layer

Ticket is a JPA entity with an identity-generated ID, optimistic-lock version, required ticket attributes, timestamps and indexes. Enums represent category, priority and status. Domain methods enforce assignment, lifecycle, editing and deletion rules.

### DTO layer

Request records describe valid input fields and contain Bean Validation annotations. Response records expose selected entity data, paginated results and summary values. API errors have a documented structure. This avoids exposing the JPA entity directly from controllers.

## Data model

| Field | Type | Description |
|---|---|---|
| id | Long | Primary key |
| version | Long | Optimistic locking value |
| title | String | Required ticket title |
| description | String | Required issue description |
| requesterEmail | String | Requester's email |
| category | Enum | HARDWARE, SOFTWARE, NETWORK, ACCESS, OTHER |
| priority | Enum | LOW, MEDIUM, HIGH, URGENT |
| status | Enum | OPEN, IN_PROGRESS, RESOLVED, CLOSED |
| assigneeEmail | String | Assigned agent (optional before starting) |
| createdAt | Instant | Creation timestamp in UTC |
| updatedAt | Instant | Latest persisted update in UTC |

The model intentionally treats requester and assignee emails as descriptive identifiers; it does not create separate user or authentication tables. This is a scoped educational backend, not a production incident-management platform.

## Lifecycle and rules

OPEN can move to IN_PROGRESS when an agent is assigned. IN_PROGRESS can move to RESOLVED or back to OPEN. RESOLVED can close or return to IN_PROGRESS. CLOSED tickets cannot be reopened. Repeating the current status is valid. Only open/in-progress tickets can be edited or assigned. Deletion is limited to OPEN tickets.

## Dependency injection

Spring's container discovers @RestController and @Service classes and builds a repository implementation automatically. Constructor injection supplies TicketService to TicketController and TicketRepository to TicketService. The seed configuration receives the repository through the ApplicationRunner bean method.

## Configuration

application.yml configures the H2 JDBC connection, port, bind address, Hibernate options and demo flag. Environment variables can override settings without modifying Java code.

## Validation and exception handling

The request records use @NotBlank, @Size, @Email and @NotNull. @Valid on controller body parameters triggers validation. Pagination bounds are checked in the service; lifecycle rules are enforced in the domain model. @RestControllerAdvice centralizes error responses, including 400 for invalid requests, 404 for missing records, 409 for conflicting operations and 500 for unexpected errors. Internal stack traces are not sent to clients.

## Transaction management

Use-case methods that mutate ticket data run in Spring-managed transactions. If an exception escapes a write operation, that transaction rolls back. Explicit flushing applies Hibernate callbacks and optimistic version checks before mapping the response. @Version detects conflicting concurrent database updates to the same entity. It does not implement a client-side If-Match/ETag contract.

## Testing

TicketDomainTest covers initial state, email normalization, invalid transitions and the complete support lifecycle. TicketApiIntegrationTest is intended to run with an isolated H2 in-memory database and MockMvc, verifying the API contract, persistence, search, filters, pagination and error handling.

## Work description

Developed ServiceDesk, a structured RESTful IT Support Ticket Management System using Java, Spring Boot, Spring Data JPA and H2. Implemented Controller, Service, Repository, DTO and domain/model layers to separate API operations, business logic, database access and data representation. Applied constructor-based dependency injection, externalized configuration and Jakarta Bean Validation. Developed CRUD endpoints, search, filtering, pagination, agent assignment, ticket lifecycle management and status summary reporting. Implemented centralized exception handling with consistent JSON responses and Spring-managed transactions for reliable data updates. Added domain and MockMvc integration tests and API testing documentation.

## Conclusion

ServiceDesk demonstrates the core requirements of structured Spring Boot backend development by combining a layered architecture, persistence, REST APIs, validation, controlled business rules, dependency injection and centralized error management.
