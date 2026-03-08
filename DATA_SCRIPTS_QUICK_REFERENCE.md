# Quick Data Scripts Reference

## Files Created

| File | Purpose |
|------|---------|
| `schema.sql` | Create database and tables |
| `data.sql` | Insert 15 sample tasks |
| `test-data.sql` | Insert test scenarios |
| `reset-data.sql` | Delete all data |
| `run-scripts.sh` | Interactive menu (Linux/Mac) |
| `run-scripts.bat` | Interactive menu (Windows) |

## Quick Start Commands

### One-Line Setup (Windows PowerShell)

```powershell
# Complete setup with sample data
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ < schema.sql; `
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < data.sql
```

### One-Line Setup (Windows Command Prompt)

```cmd
:: Complete setup with sample data
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ < schema.sql && ^
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < data.sql
```

### One-Line Setup (Linux/Mac)

```bash
# Complete setup with sample data
mysql -h 10.121.137.180 -u root -p'1Tj17cs002$' < schema.sql && \
mysql -h 10.121.137.180 -u root -p'1Tj17cs002$' task_management < data.sql
```

## Individual Script Execution

### Create Database Only
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ < src/main/resources/db/schema.sql
```

### Load Sample Data
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < src/main/resources/db/data.sql
```

### Load Test Data
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < src/main/resources/db/test-data.sql
```

### Reset Database
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < src/main/resources/db/reset-data.sql
```

## Using Interactive Scripts

### Windows
```cmd
cd src\main\resources\db
run-scripts.bat
```

### Linux/Mac
```bash
cd src/main/resources/db
chmod +x run-scripts.sh
./run-scripts.sh
```

## View Data in MySQL Client

```sql
-- Connect
mysql -h 10.121.137.180 -u root -p1Tj17cs002$

-- Use database
USE task_management;

-- View all tasks
SELECT * FROM tasks;

-- View statistics
SELECT * FROM task_statistics;

-- Group by status
SELECT status, COUNT(*) FROM tasks GROUP BY status;

-- Find specific task
SELECT * FROM tasks WHERE title LIKE '%authentication%';

-- Update task
UPDATE tasks SET status='COMPLETED' WHERE id='550e8400-e29b-41d4-a716-446655440001';

-- Delete task
DELETE FROM tasks WHERE id='550e8400-e29b-41d4-a716-446655440001';
```

## Data Counts

- **data.sql**: 15 tasks
  - 3 PENDING
  - 3 IN_PROGRESS
  - 4 COMPLETED
  - 2 CANCELLED
  - 3 Edge cases

- **test-data.sql**: 30+ tasks with various scenarios
  - 10 bulk test tasks
  - 4 special character tests
  - 1 long content test
  - 3 overdue tasks
  - 3 same-day tasks
  - 4 status type tests

## Total After All Scripts

- `schema.sql` + `data.sql` = 15 tasks
- `schema.sql` + `data.sql` + `test-data.sql` = 40+ tasks

## Troubleshooting Commands

### Test MySQL Connection
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ -e "SELECT 1;"
```

### Check Database Exists
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ -e "SHOW DATABASES LIKE 'task_management';"
```

### Check Tables Exist
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management -e "SHOW TABLES;"
```

### Check Data Load
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management -e "SELECT COUNT(*) FROM tasks;"
```

### Export Data to CSV
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management \
  -e "SELECT * FROM tasks" \
  | tr '\t' ',' > tasks_export.csv
```

## API Testing After Data Load

```bash
# Create task
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title":"New Task",
    "description":"Test",
    "status":"PENDING",
    "dueDate":"2026-04-30"
  }'

# Get all tasks
curl http://localhost:8080/tasks

# Get specific task
curl http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440001

# Filter by status
curl "http://localhost:8080/tasks?status=PENDING"

# Pagination
curl "http://localhost:8080/tasks?page=0&pageSize=10"

# Update task
curl -X PUT http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440001 \
  -H "Content-Type: application/json" \
  -d '{
    "title":"Updated",
    "description":"Updated",
    "status":"COMPLETED",
    "dueDate":"2026-05-30"
  }'

# Delete task
curl -X DELETE http://localhost:8080/tasks/550e8400-e29b-41d4-a716-446655440001
```

## Path to Data Scripts

```
src/main/resources/db/
├── schema.sql          # Create database and tables
├── data.sql            # Sample data (15 tasks)
├── test-data.sql       # Test scenarios
├── reset-data.sql      # Clear all data
├── setup.sh            # Automated setup (Linux/Mac)
├── setup.bat           # Automated setup (Windows)
├── run-scripts.sh      # Interactive menu (Linux/Mac)
└── run-scripts.bat     # Interactive menu (Windows)
```

## Environment Variables (Optional)

If you prefer to use environment variables instead of hardcoding password:

#### Linux/Mac
```bash
export MYSQL_PWD=1Tj17cs002$
mysql -h 10.121.137.180 -u root < schema.sql
mysql -h 10.121.137.180 -u root task_management < data.sql
```

#### Windows PowerShell
```powershell
$env:MYSQL_PWD = "1Tj17cs002$"
mysql -h 10.121.137.180 -u root < schema.sql
mysql -h 10.121.137.180 -u root task_management < data.sql
```

## Safety Notes

⚠️ **Warning:** `reset-data.sql` deletes all data
- Always backup before running reset
- Use in development environment only
- Not recommended for production

✅ **Safe Operations:**
- Reading with `SELECT` statements
- Viewing statistics with `task_statistics` view
- Testing with sample UUIDs (550e8400-e29b-41d4-a716-446655440XXX)
