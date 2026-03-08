# CREATE TABLE Scripts for Task Management System

## Complete Database Setup

### Database and Table Creation

```sql
-- =============================================
-- Create Database
-- =============================================
CREATE DATABASE IF NOT EXISTS task_management;
USE task_management;

-- =============================================
-- Create Tasks Table
-- =============================================
CREATE TABLE IF NOT EXISTS tasks (
    id VARCHAR(36) PRIMARY KEY COMMENT 'Unique task identifier (UUID)',
    title VARCHAR(255) NOT NULL COMMENT 'Task title',
    description LONGTEXT COMMENT 'Task description',
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING' COMMENT 'Task status',
    due_date DATE NOT NULL COMMENT 'Task due date',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Record creation timestamp',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Record last update timestamp',
    INDEX idx_status (status),
    INDEX idx_due_date (due_date),
    INDEX idx_status_due_date (status, due_date),
    INDEX idx_created_at (created_at),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Task records table';

-- =============================================
-- Create Statistics View
-- =============================================
CREATE OR REPLACE VIEW task_statistics AS
SELECT
    status,
    COUNT(*) as count,
    MIN(due_date) as earliest_due_date,
    MAX(due_date) as latest_due_date
FROM tasks
GROUP BY status;

-- =============================================
-- Verify Setup
-- =============================================
SELECT 'Database setup complete!' as status;
SHOW TABLES;
DESCRIBE tasks;
SELECT * FROM information_schema.TABLES WHERE TABLE_SCHEMA='task_management';
```

## Table Specifications

### tasks Table

#### Columns

| Column | Type | Null | Key | Default | Extra | Comment |
|--------|------|------|-----|---------|-------|---------|
| id | VARCHAR(36) | NO | PRI | NULL | | Unique task identifier (UUID) |
| title | VARCHAR(255) | NO | | NULL | | Task title |
| description | LONGTEXT | YES | | NULL | | Task description |
| status | ENUM(...) | NO | MUL | PENDING | | Task status |
| due_date | DATE | NO | MUL | NULL | | Task due date |
| created_at | DATETIME | NO | MUL | CURRENT_TIMESTAMP | | Record creation timestamp |
| updated_at | DATETIME | NO | MUL | CURRENT_TIMESTAMP | on update CURRENT_TIMESTAMP | Record last update timestamp |

#### Table Properties

- **Engine:** InnoDB
- **Charset:** utf8mb4
- **Collation:** utf8mb4_unicode_ci
- **Comment:** Task records table

#### Indexes

| Index Name | Columns | Type |
|------------|---------|------|
| PRIMARY | id | UNIQUE |
| idx_status | status | INDEX |
| idx_due_date | due_date | INDEX |
| idx_status_due_date | status, due_date | INDEX |
| idx_created_at | created_at | INDEX |
| idx_updated_at | updated_at | INDEX |

#### ENUM Status Values

- `PENDING` - Task not started
- `IN_PROGRESS` - Task currently being worked on
- `COMPLETED` - Task finished
- `CANCELLED` - Task cancelled

## Index Strategy

```sql
-- Status Index (for filtering)
-- Used by: SELECT * FROM tasks WHERE status = 'PENDING'
CREATE INDEX idx_status ON tasks(status);

-- Due Date Index (for sorting)
-- Used by: SELECT * FROM tasks ORDER BY due_date ASC
CREATE INDEX idx_due_date ON tasks(due_date);

-- Composite Index (for combined queries)
-- Used by: SELECT * FROM tasks WHERE status = 'PENDING' ORDER BY due_date
CREATE INDEX idx_status_due_date ON tasks(status, due_date);

-- Created At Index (for time-based queries)
-- Used by: SELECT * FROM tasks WHERE created_at > DATE_SUB(NOW(), INTERVAL 7 DAY)
CREATE INDEX idx_created_at ON tasks(created_at);

-- Updated At Index (for recent updates)
-- Used by: SELECT * FROM tasks ORDER BY updated_at DESC
CREATE INDEX idx_updated_at ON tasks(updated_at);
```

## Viewing Table Information

```sql
-- Describe table structure
DESCRIBE tasks;
DESC tasks;

-- Show CREATE TABLE statement
SHOW CREATE TABLE tasks\G

-- Show indexes
SHOW INDEXES FROM tasks;
SHOW INDEX FROM tasks;

-- Show table statistics
SELECT * FROM information_schema.TABLES WHERE TABLE_NAME='tasks';

-- Show column information
SELECT * FROM information_schema.COLUMNS WHERE TABLE_NAME='tasks';
```

## Modifications and Maintenance

### Add Column
```sql
-- Example: Add a priority column
ALTER TABLE tasks ADD COLUMN priority INT DEFAULT 0 AFTER status;
```

### Drop Column
```sql
-- Example: Remove a column
ALTER TABLE tasks DROP COLUMN priority;
```

### Modify Column
```sql
-- Example: Change title length
ALTER TABLE tasks MODIFY COLUMN title VARCHAR(500);
```

### Add Index
```sql
ALTER TABLE tasks ADD INDEX idx_new_column (new_column);
```

### Drop Index
```sql
ALTER TABLE tasks DROP INDEX idx_status;
```

### Rename Table
```sql
ALTER TABLE tasks RENAME TO task_items;
```

### Change Engine
```sql
ALTER TABLE tasks ENGINE=MyISAM;
```

## Sample Data for Testing

```sql
-- Insert test data
INSERT INTO tasks (id, title, description, status, due_date) VALUES
('550e8400-e29b-41d4-a716-446655440001', 'Task 1', 'Description 1', 'PENDING', DATE_ADD(CURDATE(), INTERVAL 1 DAY)),
('550e8400-e29b-41d4-a716-446655440002', 'Task 2', 'Description 2', 'IN_PROGRESS', DATE_ADD(CURDATE(), INTERVAL 2 DAY)),
('550e8400-e29b-41d4-a716-446655440003', 'Task 3', 'Description 3', 'COMPLETED', DATE_ADD(CURDATE(), INTERVAL 3 DAY)),
('550e8400-e29b-41d4-a716-446655440004', 'Task 4', 'Description 4', 'CANCELLED', DATE_ADD(CURDATE(), INTERVAL 4 DAY));

-- Verify insert
SELECT * FROM tasks;
```

## Table Recreation (if needed)

```sql
-- Drop and recreate (destructive!)
DROP TABLE IF EXISTS tasks;

-- Then recreate with CREATE TABLE statement above
```

## Storage Information

```sql
-- Check table size
SELECT
    table_name,
    ROUND(((data_length + index_length) / 1024 / 1024), 2) AS size_mb
FROM information_schema.TABLES
WHERE table_schema='task_management'
AND table_name='tasks';

-- Check row count
SELECT COUNT(*) as total_rows FROM tasks;

-- Check space usage
SELECT table_name, data_free FROM information_schema.TABLES
WHERE table_schema='task_management' AND table_name='tasks';
```

## Backup and Recovery

### Backup Table Structure
```bash
mysqldump -h 10.121.137.180 -u root -p1Tj17cs002$ --no-data task_management tasks > tasks_schema.sql
```

### Backup Table Data
```bash
mysqldump -h 10.121.137.180 -u root -p1Tj17cs002$ task_management tasks > tasks_backup.sql
```

### Restore from Backup
```bash
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < tasks_backup.sql
```

## Performance Optimization Queries

```sql
-- Analyze table for query optimization
ANALYZE TABLE tasks;

-- Check table for errors
CHECK TABLE tasks;

-- Optimize table
OPTIMIZE TABLE tasks;

-- Show execution plan
EXPLAIN SELECT * FROM tasks WHERE status='PENDING' ORDER BY due_date;
EXPLAIN ANALYZE SELECT * FROM tasks WHERE status='PENDING' ORDER BY due_date;
```

## Table Statistics

```sql
-- Show table creation details
SHOW CREATE TABLE tasks\G

-- Show current AUTO_INCREMENT
SHOW TABLE STATUS WHERE Name='tasks'\G

-- Show table engine
SELECT TABLE_NAME, ENGINE FROM information_schema.TABLES WHERE TABLE_NAME='tasks';

-- Show charset and collation
SELECT TABLE_NAME, TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_NAME='tasks';
```

## Data Integrity and Constraints

```sql
-- Check for NULL values in required columns
SELECT * FROM tasks WHERE title IS NULL OR due_date IS NULL OR status IS NULL;

-- Check for invalid status values
SELECT * FROM tasks WHERE status NOT IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED');

-- Check for duplicate IDs
SELECT id, COUNT(*) FROM tasks GROUP BY id HAVING COUNT(*) > 1;

-- Check for orphaned records (records without required data)
SELECT id FROM tasks WHERE created_at IS NULL OR updated_at IS NULL;
```

## View Definition

### task_statistics View

```sql
-- View all task counts by status
SELECT * FROM task_statistics;

-- Output:
-- status         | count | earliest_due_date | latest_due_date
-- PENDING        |   5   | 2026-03-10        | 2026-04-15
-- IN_PROGRESS    |   3   | 2026-03-12        | 2026-03-25
-- COMPLETED      |   15  | 2026-02-01        | 2026-03-08
-- CANCELLED      |   2   | 2026-04-20        | 2026-05-01
```

## Quick Setup Script

```bash
#!/bin/bash
# Create tables and load sample data

echo "Creating database and tables..."
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ < schema.sql

echo "Loading sample data..."
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management < data.sql

echo "Verifying setup..."
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management -e "SELECT COUNT(*) as 'Total Tasks' FROM tasks;"
mysql -h 10.121.137.180 -u root -p1Tj17cs002$ task_management -e "SELECT * FROM task_statistics;"

echo "Setup complete!"
```

## Key Points

✅ **Persistence:** All data stored in MySQL
✅ **Transactions:** InnoDB engine for ACID compliance
✅ **Indexing:** Optimized for common queries
✅ **Auto-timestamps:** created_at and updated_at managed automatically
✅ **Data Types:** Proper types for each column
✅ **Constraints:** NOT NULL where required
✅ **Scalability:** utf8mb4 supports emoji and special characters
✅ **Views:** Task statistics available via view
