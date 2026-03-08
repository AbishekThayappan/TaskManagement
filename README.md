# Task Management System API

A sophisticated, production-ready backend for a Task Management System built with Java, Spring Boot, and following Domain-Driven Design (DDD) and Test-Driven Development (TDD) principles.

## Overview

The Task Management System provides a complete REST API for managing tasks with the following features:

- **CRUD Operations**: Create, read, update, and delete tasks
- **Task Filtering**: Filter tasks by status
- **Pagination**: Paginate through task results
- **Date Validation**: Ensure due dates are in the future
- **Clean Architecture**: Separated into Domain, Application, and Infrastructure layers
- **Comprehensive Testing**: 80%+ test coverage with unit and integration tests
- **Error Handling**: Centralized exception handling with meaningful error messages

## Technology Stack

- **Language**: Java 17+
- **Framework**: Spring Boot 3.2.0
- **Testing**: JUnit 5, Mockito, Spring Test
- **Build Tool**: Maven 3.6+
- **Data Storage**: In-memory ConcurrentHashMap (no database required)

## Prerequisites

- Java 17 or higher
- Maven 3.6.0 or higher
- Git (optional)

### Verify Installation

```bash
java -version
mvn -version
```

## Project Structure

```
task-management-system/
├── src/
│   ├── main/java/com/taskmanagement/
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   ├── Task.java (Aggregate root)
│   │   │   │   ├── TaskId.java (Value object)
│   │   │   │   ├── TaskStatus.java (Enum)
│   │   │   │   └── TaskTitle.java (Value object)
│   │   │   ├── repository/
│   │   │   │   └── TaskRepository.java (Interface)
│   │   │   └── service/
│   │   │       └── TaskDomainService.java
│   │   ├── application/
│   │   │   ├── dto/
│   │   │   │   ├── CreateTaskRequest.java
│   │   │   │   ├── UpdateTaskRequest.java
│   │   │   │   └── TaskResponse.java
│   │   │   └── service/
│   │   │       └── TaskApplicationService.java
│   │   ├── infrastructure/
│   │   │   ├── repository/
│   │   │   │   └── InMemoryTaskRepository.java
│   │   │   ├── controller/
│   │   │   │   └── TaskController.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── TaskNotFoundException.java
│   │   │   │   └── InvalidTaskException.java
│   │   │   └── config/
│   │   └── TaskManagementApplication.java
│   └── test/java/com/taskmanagement/
│       ├── domain/
│       ├── application/
│       └── infrastructure/
├── pom.xml
└── README.md
```

## Installation & Setup

### Step 1: Clone or Download the Project

```bash
# If downloaded as ZIP
unzip task-management-system.zip
cd task-management-system

# Or if cloned from Git
git clone <repository-url>
cd task-management-system
```

### Step 2: Build the Project

```bash
# Clean and build the project
mvn clean install

# Or just compile without running tests
mvn clean compile
```

### Step 3: Run the Application

```bash
# Start the Spring Boot application
mvn spring-boot:run

# Or using Java directly after building
java -jar target/taskmanagement-1.0.0.jar
```

The application will start on `http://localhost:8080`

### Step 4: Verify the Application is Running

```bash
# Health check endpoint
curl http://localhost:8080/actuator/health
```

## Running Tests

### Run All Tests

```bash
mvn test
```

### Run Specific Test Class

```bash
mvn test -Dtest=TaskTest
mvn test -Dtest=TaskControllerIntegrationTest
```

### Run with Coverage Report

```bash
mvn clean test jacoco:report
# Coverage report will be available at: target/site/jacoco/index.html
```

## API Endpoints

Base URL: `http://localhost:8080/tasks`

### 1. Create Task
**POST** `/tasks`

Create a new task with a title, optional description, status, and due date.

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "title": "Implement API",
  "description": "Implement the REST API endpoints",
  "status": "PENDING",
  "dueDate": "2025-03-15"
}
```

**Required Fields:**
- `title` (string): Task title (mandatory)
- `dueDate` (date): Due date in format YYYY-MM-DD (mandatory, must be in the future)

**Optional Fields:**
- `description` (string): Task description
- `status` (enum): Task status - PENDING, IN_PROGRESS, DONE (default: PENDING)

**Response:** `201 Created`
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "Implement API",
  "description": "Implement the REST API endpoints",
  "status": "PENDING",
  "dueDate": "2025-03-15",
  "createdAt": "2025-03-05T10:30:00",
  "updatedAt": "2025-03-05T10:30:00"
}
```

**Example using curl:**
```bash
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Implement API",
    "description": "Implement the REST API endpoints",
    "status": "PENDING",
    "dueDate": "2025-03-15"
  }'
```

---

### 2. Get Task by ID
**GET** `/tasks/{id}`

Retrieve a specific task by its ID.

**Response:** `200 OK`
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "Implement API",
  "description": "Implement the REST API endpoints",
  "status": "PENDING",
  "dueDate": "2025-03-15",
  "createdAt": "2025-03-05T10:30:00",
  "updatedAt": "2025-03-05T10:30:00"
}
```

**Error Response:** `404 Not Found`
```json
{
  "timestamp": "2025-03-05T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Task with ID invalid-id not found",
  "details": ["Task with ID invalid-id not found"]
}
```

**Example using curl:**
```bash
curl http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440000
```

---

### 3. Update Task
**PUT** `/tasks/{id}`

Update an existing task. All fields are optional; only provided fields will be updated.

**Request Body:**
```json
{
  "title": "Updated Title",
  "description": "Updated description",
  "status": "IN_PROGRESS",
  "dueDate": "2025-03-20"
}
```

**Response:** `200 OK`
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "Updated Title",
  "description": "Updated description",
  "status": "IN_PROGRESS",
  "dueDate": "2025-03-20",
  "createdAt": "2025-03-05T10:30:00",
  "updatedAt": "2025-03-05T11:00:00"
}
```

**Error Response:** `404 Not Found` or `400 Bad Request`

**Example using curl:**
```bash
curl -X PUT http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440000 \
  -H "Content-Type: application/json" \
  -d '{
    "status": "IN_PROGRESS",
    "dueDate": "2025-03-20"
  }'
```

---

### 4. Delete Task
**DELETE** `/tasks/{id}`

Delete a task by its ID.

**Response:** `204 No Content`

**Error Response:** `404 Not Found`
```json
{
  "timestamp": "2025-03-05T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Task with ID invalid-id not found",
  "details": ["Task with ID invalid-id not found"]
}
```

**Example using curl:**
```bash
curl -X DELETE http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440000
```

---

### 5. List All Tasks
**GET** `/tasks?status={status}&page={page}&pageSize={pageSize}`

Retrieve all tasks with optional filtering and pagination. Results are sorted by due date.

**Query Parameters:**
- `status` (optional): Filter by status - PENDING, IN_PROGRESS, DONE
- `page` (optional, default: 0): Page number for pagination (0-indexed)
- `pageSize` (optional, default: 10): Number of tasks per page

**Response:** `200 OK`
```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "title": "Task 1",
    "description": "Description 1",
    "status": "PENDING",
    "dueDate": "2025-03-10",
    "createdAt": "2025-03-05T10:30:00",
    "updatedAt": "2025-03-05T10:30:00"
  },
  {
    "id": "660e8400-e29b-41d4-a716-446655440001",
    "title": "Task 2",
    "description": "Description 2",
    "status": "IN_PROGRESS",
    "dueDate": "2025-03-15",
    "createdAt": "2025-03-05T11:00:00",
    "updatedAt": "2025-03-05T11:00:00"
  }
]
```

**Example using curl:**
```bash
# List all tasks
curl http://localhost:8080/tasks

# Filter by status
curl "http://localhost:8080/tasks?status=PENDING"

# Pagination
curl "http://localhost:8080/tasks?page=0&pageSize=5"

# Combined
curl "http://localhost:8080/tasks?status=IN_PROGRESS&page=0&pageSize=10"
```

---

## Task Status Values

- **PENDING**: Task is created but not started
- **IN_PROGRESS**: Task is currently being worked on
- **DONE**: Task is completed

## Date Format

All dates must be in ISO 8601 format: `YYYY-MM-DD`

Example: `2025-03-15`

## Error Responses

All error responses follow this format:

```json
{
  "timestamp": "2025-03-05T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Descriptive error message",
  "details": [
    "Detailed error information",
    "Additional details if applicable"
  ]
}
```

### Common Error Codes

| Status | Error | Cause |
|--------|-------|-------|
| 400 | Bad Request | Invalid input, validation failed |
| 404 | Not Found | Task ID does not exist |
| 500 | Internal Server Error | Unexpected server error |

## Validation Rules

1. **Title**: Required, must not be empty
2. **Due Date**: Required, must be in the future (today or later)
3. **Status**: Optional, must be one of: PENDING, IN_PROGRESS, DONE
4. **Description**: Optional, can be empty string

## Example Workflows

### Workflow 1: Create and List Tasks

```bash
# Create first task
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Design Database",
    "status": "PENDING",
    "dueDate": "2025-03-10"
  }'

# Create second task
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Implement Backend",
    "status": "PENDING",
    "dueDate": "2025-03-15"
  }'

# List all tasks
curl http://localhost:8080/tasks
```

### Workflow 2: Update Task Status

```bash
# Get task ID (from previous response)
TASK_ID="550e8400-e29b-41d4-a716-446655440000"

# Update status to IN_PROGRESS
curl -X PUT http://localhost:8080/tasks/$TASK_ID \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_PROGRESS"}'

# Later, mark as DONE
curl -X PUT http://localhost:8080/tasks/$TASK_ID \
  -H "Content-Type: application/json" \
  -d '{"status": "DONE"}'
```

### Workflow 3: Filter and Paginate

```bash
# Get all PENDING tasks
curl "http://localhost:8080/tasks?status=PENDING"

# Get all IN_PROGRESS tasks, paginated
curl "http://localhost:8080/tasks?status=IN_PROGRESS&page=0&pageSize=5"

# Get completed tasks
curl "http://localhost:8080/tasks?status=DONE"
```

## Application Properties

The application can be configured through `application.properties`:

```properties
spring.application.name=task-management-system
spring.mvc.servlet.path=/
server.port=8080
logging.level.root=INFO
logging.level.com.taskmanagement=DEBUG
```

To use custom properties, create an `application-custom.properties` file and run:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.config.name=application-custom"
```

## Architecture

### Domain Layer
- **Models**: Task (aggregate root), TaskId, TaskStatus, TaskTitle (value objects)
- **Repository Interface**: Defines persistence contract
- **Domain Service**: Contains business logic and validation

### Application Layer
- **DTOs**: Request and response objects for API contracts
- **Application Service**: Orchestrates domain logic, handles use cases
- **Validation**: Uses Jakarta Validation for input validation

### Infrastructure Layer
- **Controller**: HTTP request handlers
- **Repository Implementation**: In-memory data store
- **Exception Handler**: Centralized error handling
- **Configuration**: Spring Bean definitions

## Design Patterns Used

- **Domain-Driven Design (DDD)**: Separation of concerns with layered architecture
- **Value Objects**: TaskId, TaskTitle for type-safe programming
- **Repository Pattern**: Abstraction of data access logic
- **Dependency Injection**: Spring IoC container
- **Exception Handling**: Global exception handler

## Contributing

To enhance the application:

1. Follow the existing code structure and naming conventions
2. Write tests for all new features (TDD approach)
3. Maintain 80%+ test coverage
4. Update API documentation in README

## Troubleshooting

### Port Already in Use
If port 8080 is already in use:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### Build Failure
Clear Maven cache and rebuild:
```bash
mvn clean install -U
```

### Test Failures
Run tests with more verbose output:
```bash
mvn test -e -X
```

## Performance

- In-memory storage provides O(1) lookup for task retrieval
- Concurrent data structure ensures thread-safety
- Sorting by due date happens at retrieval time
- Pagination reduces memory footprint for large datasets

## Future Enhancements

- Database persistence (PostgreSQL, MySQL)
- Authentication and authorization
- Task categories and tags
- Task dependencies
- Subtasks support
- Task history and audit logs
- REST API documentation with Swagger/OpenAPI
- Cache layer optimization

## License

This project is provided as-is for educational and development purposes.

## Support

For issues or questions, refer to the test files for usage examples:
- `TaskControllerIntegrationTest.java` - API endpoint examples
- `TaskApplicationServiceTest.java` - Business logic examples
- Domain tests demonstrate value object usage

---

## Summary

This Task Management System demonstrates professional Java development practices with clean architecture, comprehensive testing, and proper separation of concerns. The implementation follows DDD principles to create maintainable, scalable code.

For detailed technical information, refer to the source code comments and javadocs in the implementation files.
