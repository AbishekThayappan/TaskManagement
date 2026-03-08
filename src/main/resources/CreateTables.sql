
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