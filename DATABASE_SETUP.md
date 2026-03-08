# Task Management System - Database Setup Guide

## Overview
This document explains how to set up the MySQL database for the Task Management System.

## Database Configuration

### Connection Details
- **Host:** 10.121.137.180
- **Port:** 3306
- **Username:** root
- **Password:** (Use environment variable `DB_PASSWORD`)
- **Database:** task_management

### ⚠️ IMPORTANT SECURITY NOTE

**DO NOT commit database credentials in code or configuration files.**

The application uses environment variables for sensitive data:
- `DB_HOST` - Database hostname
- `DB_USERNAME` - Database username
- `DB_PASSWORD` - Database password

## Setup Instructions

### Option 1: Using Setup Scripts (Recommended)

#### On Windows:
1. Navigate to the database directory:
   ```bash
   cd src/main/resources/db
   ```

2. Ensure MySQL is installed and the `mysql` command is in your PATH

3. Run the setup script:
   ```bash
   setup.bat
   ```

#### On Linux/Mac:
1. Navigate to the database directory:
   ```bash
   cd src/main/resources/db
   ```

2. Make the script executable:
   ```bash
   chmod +x setup.sh
   ```

3. Run the setup script:
   ```bash
   ./setup.sh
   ```

### Option 2: Manual Setup

1. Open MySQL client:
   ```bash
   mysql -h 10.121.137.180 -u root -p
   ```

2. Execute the schema script:
   ```sql
   source src/main/resources/db/schema.sql
   ```

### Option 3: Using Docker

If you prefer to use Docker for MySQL:

```bash
docker run --name task-management-mysql \
  -e MYSQL_ROOT_PASSWORD=1Tj17cs002$ \
  -e MYSQL_DATABASE=task_management \
  -p 3306:3306 \
  -v schema.sql:/docker-entrypoint-initdb.d/schema.sql \
  mysql:latest
```

## Database Schema

### Tables

#### `tasks`
Stores task records with the following columns:

| Column | Type | Description |
|--------|------|-------------|
| `id` | VARCHAR(36) | Unique task identifier (UUID) - Primary Key |
| `title` | VARCHAR(255) | Task title (NOT NULL) |
| `description` | LONGTEXT | Task description |
| `status` | ENUM | Task status: PENDING, IN_PROGRESS, COMPLETED, CANCELLED |
| `due_date` | DATE | Task due date (NOT NULL) |
| `created_at` | DATETIME | Record creation timestamp |
| `updated_at` | DATETIME | Record last update timestamp |

#### Indexes
- `idx_status` - For filtering by status
- `idx_due_date` - For sorting/filtering by due date
- `idx_status_due_date` - For combined status and due date queries
- `idx_created_at` - For created date queries
- `idx_updated_at` - For updated date queries

### Views
- `task_statistics` - Analytics view showing task count by status

## Running the Application

### Using Environment Variables (Linux/Mac)
```bash
export DB_HOST=10.121.137.180
export DB_USERNAME=root
export DB_PASSWORD=1Tj17cs002$

mvn spring-boot:run
```

### Using Environment Variables (Windows)
```cmd
set DB_HOST=10.121.137.180
set DB_USERNAME=root
set DB_PASSWORD=1Tj17cs002$

mvn spring-boot:run
```

### Using Application Properties
Create an `application-mysql.properties` file:
```properties
spring.datasource.url=jdbc:mysql://10.121.137.180:3306/task_management?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=1Tj17cs002$
```

Then run with the profile:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=mysql"
```

## Switching Between Repositories

### Using MySQL (Production)
In `application.properties`:
```properties
app.repository.type=mysql
```

### Using In-Memory Repository (Development/Testing)
In `application.properties`:
```properties
app.repository.type=memory
# or remove the app.repository.type property entirely
```

## Useful Database Commands

### View all tasks:
```sql
SELECT * FROM tasks;
```

### View tasks by status:
```sql
SELECT * FROM tasks WHERE status = 'PENDING' ORDER BY due_date ASC;
```

### View task statistics:
```sql
SELECT * FROM task_statistics;
```

### Delete all tasks:
```sql
DELETE FROM tasks;
```

### Reset auto-increment (if using auto-generated IDs):
```sql
ALTER TABLE tasks AUTO_INCREMENT = 1;
```

## Troubleshooting

### Connection Refused Error
- Verify MySQL is running on 10.121.137.180:3306
- Check firewall rules allow connections to MySQL port
- Verify username and password are correct

### Database Does Not Exist Error
- Run `setup.bat` or `setup.sh` to create the database
- Or manually execute the `schema.sql` file

### Permission Denied Error
- Ensure the MySQL user has appropriate permissions
- Grant permissions:
  ```sql
  GRANT ALL PRIVILEGES ON task_management.* TO 'root'@'%';
  FLUSH PRIVILEGES;
  ```

### JPA Validation Error
If using `spring.jpa.hibernate.ddl-auto=validate`:
- Ensure tables exist before running the application
- Change to `create` or `create-drop` for auto-creation (not recommended for production)

## Data Retention

The application uses `ddl-auto=validate` which means:
- Tables must exist before application startup
- Application will validate schema but won't create/modify tables
- Your data is safe from accidental schema changes

To allow automatic creation during development:
```properties
spring.jpa.hibernate.ddl-auto=create
```

## Next Steps

1. Run the database setup script (schema.sql)
2. Configure environment variables
3. Start the Spring Boot application
4. Test API endpoints to verify database connection

For more information, see the main project README.
