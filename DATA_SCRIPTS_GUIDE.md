# Data Scripts Guide

This guide explains how to use the data scripts for the Task Management System.

## Available Data Scripts

### 1. **schema.sql** - Database Schema Creation
Creates the database and tables. Run this first.

```bash
mysql -h 10.121.137.180 -u root -p < schema.sql
```

### 2. **data.sql** - Sample Data (15 Tasks)
Inserts realistic sample data with:
- 3 PENDING tasks
- 3 IN_PROGRESS tasks
- 4 COMPLETED tasks
- 2 CANCELLED tasks
- 3 Edge case tasks

```bash
mysql -h 10.121.137.180 -u root -p task_management < data.sql
```

### 3. **reset-data.sql** - Clear All Data
Deletes all tasks and resets the database.

```bash
mysql -h 10.121.137.180 -u root -p task_management < reset-data.sql
```

### 4. **test-data.sql** - Comprehensive Test Scenarios
Inserts data for testing different scenarios:
- Bulk testing (10 tasks)
- Edge cases with special characters
- Long content validation
- Past due dates
- Same day due dates
- All status types

```bash
mysql -h 10.121.137.180 -u root -p task_management < test-data.sql
```

## Step-by-Step Setup

### First Time Setup

```bash
# 1. Create database and tables
mysql -h 10.121.137.180 -u root -p < schema.sql

# 2. Insert sample data
mysql -h 10.121.137.180 -u root -p task_management < data.sql

# 3. Verify data was inserted
mysql -h 10.121.137.180 -u root -p task_management -e "SELECT COUNT(*) as 'Total Tasks' FROM tasks;"
```

### Clear and Reload Data

```bash
# 1. Reset all data
mysql -h 10.121.137.180 -u root -p task_management < reset-data.sql

# 2. Insert fresh sample data
mysql -h 10.121.137.180 -u root -p task_management < data.sql
```

### Load Test Data

```bash
# Insert additional test scenarios
mysql -h 10.121.137.180 -u root -p task_management < test-data.sql

# Verify total count
mysql -h 10.121.137.180 -u root -p task_management -e "SELECT COUNT(*) as 'Total Tasks' FROM tasks;"
```

## Using from Command Line

### On Windows PowerShell:

```powershell
# Create database and tables
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ < schema.sql

# Insert sample data
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < data.sql

# View statistics
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management -e "SELECT * FROM task_statistics;"
```

### On Linux/Mac:

```bash
# Create database and tables
mysql -h 10.121.137.180 -u root -pYourPassword < schema.sql

# Insert sample data
mysql -h 10.121.137.180 -u root -pYourPassword task_management < data.sql

# View statistics
mysql -h 10.121.137.180 -u root -pYourPassword task_management -e "SELECT * FROM task_statistics;"
```

## Using from MySQL Client

```sql
-- Connect to MySQL
mysql -h 10.121.137.180 -u root -p

-- Select the database
USE task_management;

-- Execute SQL file
SOURCE /path/to/data.sql;

-- View data statistics
SELECT * FROM task_statistics;

-- View all tasks
SELECT * FROM tasks ORDER BY due_date ASC;

-- View tasks by status
SELECT * FROM tasks WHERE status = 'PENDING' ORDER BY due_date ASC;

-- Count tasks by status
SELECT status, COUNT(*) as 'Count' FROM tasks GROUP BY status;
```

## Sample Data Details

### data.sql Contains:

| ID | Title | Status | Description |
|----|-------|--------|-------------|
| 550e8400-e29b-41d4-a716-446655440001 | Complete project documentation | PENDING | Update and finalize documentation |
| 550e8400-e29b-41d4-a716-446655440004 | Implement user authentication | IN_PROGRESS | Add JWT authentication |
| 550e8400-e29b-41d4-a716-446655440007 | Setup project repository | COMPLETED | Initialize Git and CI/CD |
| 550e8400-e29b-41d4-a716-446655440011 | Implement email notifications | CANCELLED | Out of scope |

## Testing API with Sample Data

Once data is loaded, you can test the API:

```bash
# Get all tasks
curl http://localhost:8080/tasks

# Get pending tasks
curl "http://localhost:8080/tasks?status=PENDING&page=0&pageSize=10"

# Get completed tasks
curl "http://localhost:8080/tasks?status=COMPLETED&page=0&pageSize=10"

# Get specific task
curl http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440001

# List with pagination
curl "http://localhost:8080/tasks?page=0&pageSize=5"
```

## SQL Queries for Data Verification

```sql
-- View all tasks
SELECT id, title, status, due_date FROM tasks;

-- Group by status
SELECT status, COUNT(*) as count FROM tasks GROUP BY status;

-- View overdue tasks
SELECT id, title, status, due_date FROM tasks WHERE due_date < CURDATE();

-- View tasks due today
SELECT id, title, status FROM tasks WHERE due_date = CURDATE();

-- View upcoming tasks (next 7 days)
SELECT id, title, status, due_date FROM tasks
WHERE due_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY)
ORDER BY due_date ASC;

-- View task statistics
SELECT * FROM task_statistics;

-- View recently updated tasks
SELECT id, title, status, updated_at FROM tasks
ORDER BY updated_at DESC
LIMIT 10;

-- Count tasks by month
SELECT
    MONTH(due_date) as month,
    YEAR(due_date) as year,
    COUNT(*) as count
FROM tasks
GROUP BY YEAR(due_date), MONTH(due_date)
ORDER BY year, month;
```

## Notes

- All UUIDs in the sample data follow the format: `550e8400-e29b-41d4-a716-446655440XXX`
- Sample data includes realistic due dates and timestamps
- Use `reset-data.sql` before loading new test data to avoid duplicates
- The `task_statistics` view provides quick aggregated counts
- All scripts use `ON DUPLICATE KEY UPDATE` to handle reinserts safely

## Troubleshooting

### Error: "Access denied for user 'root'@'localhost'"
**Solution:** Make sure password is correct and user has database privileges:
```sql
GRANT ALL PRIVILEGES ON task_management.* TO 'root'@'%';
FLUSH PRIVILEGES;
```

### Error: "Database does not exist"
**Solution:** Run `schema.sql` first to create the database:
```bash
mysql -h 10.121.137.180 -u root -p < schema.sql
```

### Error: "Duplicate entry"
**Solution:** Run `reset-data.sql` before inserting data:
```bash
mysql -h 10.121.137.180 -u root -p task_management < reset-data.sql
mysql -h 10.121.137.180 -u root -p task_management < data.sql
```

## Best Practices

1. **Always backup** before running reset-data.sql
2. **Run schema.sql** only once during initial setup
3. **Insert data.sql** to get started with sample data
4. **Use test-data.sql** for testing specific scenarios
5. **Use reset-data.sql** to clean between test runs
6. **Check task_statistics view** after inserts to verify data loading
