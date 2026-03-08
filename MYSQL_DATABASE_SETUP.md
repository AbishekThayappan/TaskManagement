# Task Management System - Complete Database Setup Guide

## Overview

This guide walks you through setting up the Task Management System to use MySQL database with all CRUD operations.

## Prerequisites

- MySQL 8.0+ installed and running
- MySQL accessible at: `10.121.137.180:3306`
- MySQL root user configured with password: `1Tj17cs002$`
- Java 17+ and Maven installed
- Application source code ready

## Architecture Overview

```
Browser/Client
    ↓
REST API (TaskController:8080)
    ↓
Validation (@Valid, @NotBlank, @Min)
    ↓
Service Layer (TaskApplicationService)
    ↓
Repository Layer (MySQLTaskRepository)
    ↓
JPA/Hibernate
    ↓
MySQL Database
```

## Step 1: Create Database and Tables

### Option 1: Using Script (Recommended)

#### Windows
```cmd
cd src\main\resources\db
setup.bat
```

#### Linux/Mac
```bash
cd src/main/resources/db
chmod +x setup.sh
./setup.sh
```

### Option 2: Manual Setup

#### Windows PowerShell
```powershell
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ < src/main/resources/db/schema.sql
```

#### Linux/Mac
```bash
mysql -h 10.121.137.180 -u root -p'1Tj17cs002$' < src/main/resources/db/schema.sql
```

### Option 3: Direct MySQL Client
```sql
-- Open MySQL
mysql -h 10.121.137.180 -u root -p1Tj17cs002$

-- Execute schema
SOURCE src/main/resources/db/schema.sql;

-- Verify tables created
USE task_management;
SHOW TABLES;
DESC tasks;
```

## Step 2: Verify Database Connection

```bash
# Test MySQL connection
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ -e "SELECT 1;"

# Check database exists
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ -e "SHOW DATABASES LIKE 'task_management';"

# Check tables exist
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management -e "SHOW TABLES;"
```

## Step 3: Build Application

```bash
cd /path/to/TaskManagement
mvn clean install -DskipTests
```

## Step 4: Load Sample Data (Optional)

```cmd
# Windows
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < src\main\resources\db\data.sql
```

```bash
# Linux/Mac
mysql -h 10.121.137.180 -u root -p'1Tj17cs002$' task_management < src/main/resources/db/data.sql
```

## Step 5: Start Application with MySQL

### Configuration Options

The application can run in two modes:

#### Mode 1: MySQL Database (Default) - RECOMMENDED
```bash
mvn spring-boot:run
```

**Configuration file:** `application.properties`
**Features:**
- Persistent data storage
- Production-ready
- All CRUD operations use MySQL

#### Mode 2: In-Memory (Development)
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

**Configuration file:** `application-dev.properties`
**Features:**
- No database required
- Data cleared on restart
- Quick local testing

## Database Schema Explanation

### Table: `tasks`

```sql
CREATE TABLE tasks (
    id VARCHAR(36) PRIMARY KEY              -- UUID identifier
    title VARCHAR(255) NOT NULL             -- Task title
    description LONGTEXT                    -- Task description
    status ENUM(...) NOT NULL              -- PENDING, IN_PROGRESS, COMPLETED, CANCELLED
    due_date DATE NOT NULL                 -- Task due date
    created_at DATETIME                    -- Creation timestamp (auto)
    updated_at DATETIME                    -- Last update timestamp (auto)
)
```

### Columns

| Column | Type | Description |
|--------|------|-------------|
| `id` | VARCHAR(36) | UUID primary key |
| `title` | VARCHAR(255) | Task name (required) |
| `description` | LONGTEXT | Task description (optional) |
| `status` | ENUM | Status: PENDING, IN_PROGRESS, COMPLETED, CANCELLED |
| `due_date` | DATE | Due date (required) |
| `created_at` | DATETIME | Created timestamp (auto-set) |
| `updated_at` | DATETIME | Updated timestamp (auto-update) |

### Indexes

- `idx_status` - For filtering by status
- `idx_due_date` - For sorting by due date
- `idx_status_due_date` - For combined queries
- `idx_created_at` - For creation date queries
- `idx_updated_at` - For update time queries

## Environment Variables (Optional)

If you want to override database credentials:

### Linux/Mac
```bash
export DB_HOST=10.121.137.180
export DB_USERNAME=root
export DB_PASSWORD=1Tj17cs002$

mvn spring-boot:run
```

### Windows PowerShell
```powershell
$env:DB_HOST = "10.121.137.180"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "1Tj17cs002$"

mvn spring-boot:run
```

## Application Configuration Files

### `application.properties` (Default - MySQL)
```properties
spring.datasource.url=jdbc:mysql://10.121.137.180:3306/task_management
spring.datasource.username=root
spring.datasource.password=1Tj17cs002$
app.repository.type=mysql
```

### `application-dev.properties` (In-Memory)
```properties
app.repository.type=memory
# DataSource auto-configuration disabled
```

## CRUD Operations - Database Flow

### CREATE (POST /tasks)
```
1. Request arrives at TaskController
2. @Valid validates CreateTaskRequest
3. Service.createTask() creates domain Task
4. Repository.create() persists to database
5. TaskJpaEntity saved to MySQL
6. Response returned with created task
```

### READ (GET /tasks/{id})
```
1. Request arrives at TaskController
2. @NotBlank validates task ID
3. Service.getTask() retrieves from database
4. MySQLTaskRepository queries database
5. TaskJpaEntity converted to domain Task
6. Response returned with task data
```

### UPDATE (PUT /tasks/{id})
```
1. Request arrives at TaskController
2. Validates both ID and request body
3. Service.updateTask() fetches existing task
4. Service updates task with new values
5. Repository.update() persists to database
6. Response returned with updated task
```

### DELETE (DELETE /tasks/{id})
```
1. Request arrives at TaskController
2. @NotBlank validates task ID
3. Service.deleteTask() checks existence
4. Repository.delete() removes from database
5. Response returned (204 No Content)
```

## Testing the Database Connection

### Verify Data Persistence

```bash
# Create a task
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Task",
    "description": "Test Description",
    "status": "PENDING",
    "dueDate": "2026-12-31"
  }'

# Get all tasks
curl http://localhost:8080/tasks

# Get task by ID (replace with actual ID)
curl http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440001
```

### Check Data in MySQL

```sql
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management

-- View all tasks
SELECT * FROM tasks;

-- View by status
SELECT * FROM tasks WHERE status = 'PENDING';

-- View statistics
SELECT * FROM task_statistics;

-- Count by status
SELECT status, COUNT(*) FROM tasks GROUP BY status;
```

## Repository Implementation

### MySQLTaskRepository (Enabled)
- Uses Spring Data JPA
- Maps to TaskJpaEntity
- Converter methods: fromDomain() / toDomain()
- Conditional: `@ConditionalOnProperty(name = "app.repository.type", havingValue = "mysql")`

### InMemoryTaskRepository (Disabled)
- Fallback for development
- Uses ConcurrentHashMap
- Data lost on restart
- Conditional: `@ConditionalOnProperty(name = "app.repository.type", havingValue = "memory", matchIfMissing = true)`

## JPA Entity Configuration

### TaskJpaEntity

```java
@Entity
@Table(name = "tasks")
public class TaskJpaEntity {
    @Id
    private String id;                      // UUID

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TaskStatus status;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
```

### Conversion Methods

```java
// Domain to Entity
public static TaskJpaEntity fromDomain(Task task) {
    return new TaskJpaEntity(
        task.getId().getValue(),
        task.getTitle(),
        task.getDescription(),
        task.getStatus(),
        task.getDueDate(),
        task.getCreatedAt(),
        task.getUpdatedAt()
    );
}

// Entity to Domain
public Task toDomain() {
    return Task.create(
        TaskId.of(this.id),
        this.title,
        this.description,
        this.status,
        this.dueDate,
        this.createdAt,
        this.updatedAt
    );
}
```

## Troubleshooting

### Error: "Access denied for user 'root'"
**Cause:** Wrong password or user doesn't exist
**Solution:**
```bash
mysql -h 10.121.137.180 -u root -p
# Enter correct password
```

### Error: "Unknown database 'task_management'"
**Cause:** Database not created
**Solution:**
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ < src/main/resources/db/schema.sql
```

### Error: "Table 'tasks' doesn't exist"
**Cause:** Schema not executed
**Solution:**
```sql
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management
SOURCE src/main/resources/db/schema.sql;
```

### Error: "Connection refused"
**Cause:** MySQL not running or wrong host/port
**Solution:**
```bash
# Verify MySQL is running
mysql -h 10.121.137.180 --test-error

# Check connectivity
telnet 10.121.137.180 3306
```

### Error: "Duplicate entry" when loading data
**Cause:** Data already exists
**Solution:**
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < src/main/resources/db/reset-data.sql
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < src/main/resources/db/data.sql
```

### Application Won't Start - "Failed to configure DataSource"
**Cause:** MySQL not reachable
**Solution:**
1. Check MySQL is running
2. Check host and port
3. Check credentials
4. Try: `mysql -h 10.121.137.180 -u root -p1Tj17cs002$ -e "SELECT 1;"`

## Switching Between Modes

### Use MySQL (Production)
```properties
# In application.properties
app.repository.type=mysql
```

```bash
mvn spring-boot:run
```

### Use In-Memory (Development)
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

## Performance Tips

1. **Indexes:** Database has optimal indexes on frequently queried columns
2. **Connection Pooling:** HikariCP manages database connections
3. **Lazy Loading:** Configured for optimal performance
4. **Statement Caching:** Hibernate caches prepared statements

## Data Persistence

- All CRUD operations store data in MySQL
- Data persists across application restarts
- No in-memory fallback (unless switched to dev mode)
- All timestamps auto-managed by database

## Summary

| Aspect | Value |
|--------|-------|
| **Database** | MySQL 8.0+ |
| **Host** | 10.121.137.180:3306 |
| **Database Name** | task_management |
| **Username** | root |
| **Port** | 8080 (Application) |
| **Repository** | MySQLTaskRepository |
| **ORM** | Hibernate/JPA |
| **Data Persistence** | ✅ Enabled |
| **Sample Data** | Available in data.sql |

## Next Steps

1. ✅ Create database with schema
2. ✅ Load sample data
3. ✅ Configure application.properties
4. ✅ Build with Maven
5. ✅ Start application
6. ✅ Test API endpoints
7. ✅ Verify data in MySQL

Your application is now fully configured to use MySQL for all CRUD operations!
