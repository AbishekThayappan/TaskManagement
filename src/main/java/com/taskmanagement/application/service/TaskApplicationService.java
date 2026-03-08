package com.taskmanagement.application.service;

import com.taskmanagement.application.dto.CreateTaskRequest;
import com.taskmanagement.application.dto.TaskResponse;
import com.taskmanagement.application.dto.UpdateTaskRequest;
import com.taskmanagement.domain.model.Task;
import com.taskmanagement.domain.model.TaskId;
import com.taskmanagement.domain.model.TaskStatus;
import com.taskmanagement.domain.repository.TaskRepository;
import com.taskmanagement.domain.service.TaskDomainService;
import com.taskmanagement.infrastructure.exception.InvalidTaskException;
import com.taskmanagement.infrastructure.exception.TaskNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskApplicationService {

    private final TaskRepository taskRepository;
    private final TaskDomainService taskDomainService;

    public TaskApplicationService(TaskRepository taskRepository, TaskDomainService taskDomainService) {
        this.taskRepository = taskRepository;
        this.taskDomainService = taskDomainService;
    }

    /**
     * Create a new task
     */
    public TaskResponse createTask(CreateTaskRequest request) {
        try {
            // Create task using domain service
            Task task = taskDomainService.createTask(
                request.getTitle(),
                request.getDescription(),
                request.getDueDate()
            );

            // Persist task
            Task savedTask = taskRepository.create(task);

            return TaskResponse.fromDomain(savedTask);
        } catch (IllegalArgumentException e) {
            throw new InvalidTaskException(e.getMessage());
        }
    }

    /**
     * Get a task by ID
     */
    public TaskResponse getTask(String id) {
        TaskId taskId = TaskId.of(id);

        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new TaskNotFoundException("Task with ID " + id + " not found"));

        return TaskResponse.fromDomain(task);
    }

    /**
     * Update a task
     */
    public TaskResponse updateTask(String id, UpdateTaskRequest request) {
        TaskId taskId = TaskId.of(id);

        Task existingTask = taskRepository.findById(taskId)
            .orElseThrow(() -> new TaskNotFoundException("Task with ID " + id + " not found"));

        try {
            // Parse status if provided
            TaskStatus newStatus = request.getStatus() != null
                ? TaskStatus.valueOf(request.getStatus())
                : existingTask.getStatus();

            // Create updated task
            Task updatedTask = existingTask.update(
                request.getTitle(),
                request.getDescription(),
                newStatus,
                request.getDueDate()
            );

            // Persist updated task
            Task savedTask = taskRepository.update(updatedTask);

            return TaskResponse.fromDomain(savedTask);
        } catch (IllegalArgumentException e) {
            throw new InvalidTaskException(e.getMessage());
        }
    }

    /**
     * Delete a task
     */
    public void deleteTask(String id) {
        TaskId taskId = TaskId.of(id);

        if (!taskRepository.existsById(taskId)) {
            throw new TaskNotFoundException("Task with ID " + id + " not found");
        }

        taskRepository.delete(taskId);
    }

    /**
     * List all tasks with optional filtering and pagination
     */
    public List<TaskResponse> listAllTasks(String status, int page, int pageSize) {
        List<Task> tasks;

        if (status != null && !status.isBlank()) {
            try {
                TaskStatus taskStatus = TaskStatus.valueOf(status.toUpperCase());
                tasks = taskRepository.findByStatus(taskStatus);
            } catch (IllegalArgumentException e) {
                throw new InvalidTaskException("Invalid status: " + status);
            }
        } else {
            tasks = taskRepository.findAll();
        }

        // Apply pagination
        int fromIndex = page * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, tasks.size());

        if (fromIndex >= tasks.size()) {
            return List.of();
        }

        List<Task> paginatedTasks = tasks.subList(fromIndex, toIndex);

        return paginatedTasks.stream()
            .map(TaskResponse::fromDomain)
            .toList();
    }
}
