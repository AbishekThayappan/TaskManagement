package com.taskmanagement.domain.repository;

import com.taskmanagement.domain.model.Task;
import com.taskmanagement.domain.model.TaskId;
import com.taskmanagement.domain.model.TaskStatus;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    /**
     * Create a new task in the repository
     */
    Task create(Task task);

    /**
     * Find a task by its ID
     */
    Optional<Task> findById(TaskId taskId);

    /**
     * Update an existing task
     */
    Task update(Task task);

    /**
     * Delete a task by its ID
     */
    void delete(TaskId taskId);

    /**
     * Find all tasks
     */
    List<Task> findAll();

    /**
     * Find all tasks with optional status filter
     */
    List<Task> findByStatus(TaskStatus status);

    /**
     * Check if a task exists
     */
    boolean existsById(TaskId taskId);
}
