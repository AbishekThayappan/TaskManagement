package com.taskmanagement.domain.service;

import com.taskmanagement.domain.model.Task;
import com.taskmanagement.domain.model.TaskId;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class TaskDomainService {

    /**
     * Validate that required fields are present
     */
    public void validateTaskCreation(String title, LocalDate dueDate) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is mandatory");
        }
        if (dueDate == null) {
            throw new IllegalArgumentException("Due date is mandatory");
        }
    }

    /**
     * Validate that due date is in the future
     */
    public void validateDueDate(LocalDate dueDate) {
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date must be in the future");
        }
    }

    /**
     * Create a new task with validation
     */
    public Task createTask(String title, String description, LocalDate dueDate) {
        validateTaskCreation(title, dueDate);
        validateDueDate(dueDate);
        return Task.create(title, description, dueDate);
    }

    /**
     * Validate task ID
     */
    public void validateTaskId(String taskId) {
        if (taskId == null || taskId.isBlank()) {
            throw new IllegalArgumentException("Task ID cannot be empty");
        }
    }

    /**
     * Generate a task ID
     */
    public TaskId generateTaskId() {
        return TaskId.generate();
    }
}
