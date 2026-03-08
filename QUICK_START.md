# Quick Start - Complete MySQL Setup & Application Launch

## Prerequisites Check

Before starting, ensure:
- [ ] MySQL 8.0+ is installed and running
- [ ] Root user can connect
- [ ] Port 3306 is accessible
- [ ] Java 17+ installed
- [ ] Maven installed

## Step-by-Step Setup

### Step 1: Create Database and Tables

**Windows PowerShell:**
```powershell
cd src\main\resources\db
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ < schema.sql
```

**Windows Command Prompt:**
```cmd
cd src\main\resources\db
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ < schema.sql
```

**Linux/Mac:**
```bash
cd src/main/resources/db
mysql -h 10.121.137.180 -u root -p'1Tj17cs002$' < schema.sql
```

Expected output:
```
-- Should complete without errors
-- Database task_management created
-- Table tasks created
```

### Step 2: Load Sample Data

**Windows:**
```cmd
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < data.sql
```

**Linux/Mac:**
```bash
mysql -h 10.121.137.180 -u root -p'1Tj17cs002$' task_management < data.sql
```

### Step 3: Verify Database Setup

**Test connection:**
```cmd
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ -e "SELECT 1;"
```

**Check database exists:**
```cmd
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ -e "SHOW DATABASES LIKE 'task_management';"
```

**Check tables exist:**
```cmd
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management -e "SHOW TABLES;"
```

**Check data loaded:**
```cmd
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management -e "SELECT COUNT(*) FROM tasks;"
```

Should show: 15 (rows in tasks table)

### Step 4: Build Application

```bash
cd C:\ProfessionalDetails\TaskManagement
mvn clean install -DskipTests
```

### Step 5: Start Application with MySQL

**The application is now configured to use MySQL by default.**

```bash
mvn spring-boot:run
```

Expected output:
```
Tomcat initialized with port 8080
Starting service [Tomcat]
Started TaskManagementApplication in X seconds
```

Application running at: **http://localhost:8080**

---

## Configuration Summary

| Setting | Value |
|---------|-------|
| **Database** | MySQL 8.0+ |
| **Host** | 10.121.137.180 |
| **Port** | 3306 |
| **Database Name** | task_management |
| **Username** | root |
| **Password** | 1Tj17cs002$ |
| **Repository Mode** | MySQL (MySQLTaskRepository) |
| **App Port** | 8080 |
| **URL** | http://localhost:8080 |

---

## Test API Endpoints

Once the application is running:

### Create Task
```bash
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Task",
    "description": "Test Description",
    "status": "PENDING",
    "dueDate": "2026-12-31"
  }'
```

### Get All Tasks
```bash
curl http://localhost:8080/tasks
```

### Get Task by ID
```bash
curl http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440001
```

### Filter by Status
```bash
curl "http://localhost:8080/tasks?status=PENDING"
```

### Update Task
```bash
curl -X PUT http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440001 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Title",
    "status": "IN_PROGRESS",
    "dueDate": "2026-06-30"
  }'
```

### Delete Task
```bash
curl -X DELETE http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440001
```

---

## Verify Data in MySQL

```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management

-- View all tasks
SELECT * FROM tasks;

-- View statistics
SELECT * FROM task_statistics;

-- Group by status
SELECT status, COUNT(*) FROM tasks GROUP BY status;
```

---

## Troubleshooting

### MySQL Connection Failed

**Error:** "Can't connect to MySQL server"

**Solution:**
1. Check MySQL is running: `mysql --version`
2. Test connection: `mysql -h 10.121.137.180 -u root -p1Tj17cs002$ -e "SELECT 1;"`
3. Check firewall allows port 3306
4. Verify credentials are correct

### Database Not Found

**Error:** "Unknown database 'task_management'"

**Solution:**
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ < src/main/resources/db/schema.sql
```

### Table Not Found

**Error:** "Table 'tasks' doesn't exist"

**Solution:**
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < src/main/resources/db/schema.sql
```

### Duplicate Entry

**Error:** "Duplicate entry for key PRIMARY"

**Solution:**
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < src/main/resources/db/reset-data.sql
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < src/main/resources/db/data.sql
```

### Application Won't Start

**Error:** "Failed to configure DataSource"

**Solution:**
1. Verify MySQL connection works
2. Check credentials in `application.properties`
3. Ensure database exists: `mysql -h 10.121.137.180 -u root -p1Tj17cs002$ -e "SHOW DATABASES;"`
4. Check logs for detailed error message

---

## Architecture Overview

```
┌─────────────────────────────────────┐
│     REST Client (Browser/curl)      │
└──────────────────┬──────────────────┘
                   │ HTTP
┌──────────────────▼──────────────────┐
│   TaskController (Port 8080)        │
│  - @Valid validation                │
│  - @NotBlank for IDs                │
│  - @Min for parameters              │
└──────────────────┬──────────────────┘
                   │
┌──────────────────▼──────────────────┐
│  TaskApplicationService             │
│  - Business logic                   │
│  - No validation (done at layer 1)  │
└──────────────────┬──────────────────┘
                   │
┌──────────────────▼──────────────────┐
│  MySQLTaskRepository                │
│  - JPA integration                  │
│  - Domain ↔ Entity conversion       │
└──────────────────┬──────────────────┘
                   │
┌──────────────────▼──────────────────┐
│  Hibernate/JPA                      │
│  - ORM mapping                      │
│  - SQL generation                   │
└──────────────────┬──────────────────┘
                   │
┌──────────────────▼──────────────────┐
│   MySQL Database                    │
│   task_management.tasks             │
│   - 15 sample rows                  │
│   - 5 indexes for optimization      │
└─────────────────────────────────────┘
```

---

## Database Flow Examples

### Create Task Flow
```
1. POST /tasks
2. TaskController receives CreateTaskRequest
3. @Valid annotation validates:
   - Title is not blank (@NotBlank)
   - Status is not blank (@NotBlank)
   - DueDate is in future (@Future)
4. Valid request passed to service
5. Service calls taskDomainService.createTask()
6. Domain Task created with validation
7. Repository.create() calls JPA
8. TaskJpaEntity persisted to MySQL
9. Task returned in response
```

### Read Task Flow
```
1. GET /tasks/{id}
2. TaskController receives ID
3. @NotBlank validates ID is not blank
4. Valid ID passed to service
5. Service calls repository.findById()
6. MySQL query executed
7. TaskJpaEntity retrieved and converted to Task
8. Task returned in response (or 404 if not found)
```

### Update Task Flow
```
1. PUT /tasks/{id}
2. TaskController validates ID and request body
3. Service fetches existing task from database
4. Service updates task with new values
5. Repository.update() persists to MySQL
6. Updated task returned in response
```

### Delete Task Flow
```
1. DELETE /tasks/{id}
2. TaskController validates ID
3. Service checks task exists
4. Repository.delete() removes from MySQL
5. 204 No Content response returned
```

---

## What's Included

### Application Files
- ✅ Spring Boot REST API
- ✅ Validation at controller layer
- ✅ Domain-driven design
- ✅ JPA/Hibernate integration
- ✅ MySQL repository implementation
- ✅ In-memory fallback (optional)

### Database Files
- ✅ `schema.sql` - Create database and tables
- ✅ `data.sql` - Load 15 sample tasks
- ✅ `test-data.sql` - Load 30+ test scenarios
- ✅ `reset-data.sql` - Clear all data
- ✅ `setup.bat` / `setup.sh` - Automated setup
- ✅ `run-scripts.bat` / `run-scripts.sh` - Interactive menu

### Configuration Files
- ✅ `application.properties` - MySQL (default)
- ✅ `application-dev.properties` - In-memory (optional)

---

## Next Steps

1. ✅ Create MySQL database
2. ✅ Load sample data
3. ✅ Start application
4. ✅ Test API endpoints
5. ✅ Verify data persists in MySQL

---

## Support

If you encounter issues:

1. Check MySQL connection: `mysql -h 10.121.137.180 -u root -p1Tj17cs002$`
2. Verify database exists: `SHOW DATABASES;`
3. Check tables: `USE task_management; SHOW TABLES;`
4. View application logs: Check Maven output
5. Test endpoint: `curl http://localhost:8080/tasks`

Congratulations! Your Task Management System is now fully configured with MySQL!
