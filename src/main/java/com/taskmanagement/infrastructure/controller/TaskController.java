package com.taskmanagement.infrastructure.controller;

import com.taskmanagement.application.dto.CreateTaskRequest;
import com.taskmanagement.application.dto.TaskResponse;
import com.taskmanagement.application.dto.UpdateTaskRequest;
import com.taskmanagement.application.service.TaskApplicationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@Validated
public class TaskController {

    private final TaskApplicationService taskApplicationService;

    public TaskController(TaskApplicationService taskApplicationService) {
        this.taskApplicationService = taskApplicationService;
    }

    /**
     * Create a new task
     * POST /tasks
     */
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request) {
        TaskResponse response = taskApplicationService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get a task by ID
     * GET /tasks/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable @NotBlank(message = "Task ID cannot be blank") String id) {
        TaskResponse response = taskApplicationService.getTask(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Update a task
     * PUT /tasks/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable @NotBlank(message = "Task ID cannot be blank") String id,
            @Valid @RequestBody UpdateTaskRequest request) {
        TaskResponse response = taskApplicationService.updateTask(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a task
     * DELETE /tasks/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable @NotBlank(message = "Task ID cannot be blank") String id) {
        taskApplicationService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * List all tasks with optional filtering and pagination
     * GET /tasks?status=PENDING&page=0&pageSize=10
     */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> listTasks(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be greater than or equal to 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "Page size must be greater than 0") int pageSize) {
        List<TaskResponse> tasks = taskApplicationService.listAllTasks(status, page, pageSize);
        return ResponseEntity.ok(tasks);
    }
}

