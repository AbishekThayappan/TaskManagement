package com.taskmanagement.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Task {
    private final TaskId id;
    private final TaskTitle title;
    private final String description;
    private final TaskStatus status;
    private final LocalDate dueDate;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private Task(TaskId id, TaskTitle title, String description, TaskStatus status,
                 LocalDate dueDate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "TaskId cannot be null");
        this.title = Objects.requireNonNull(title, "TaskTitle cannot be null");
        this.description = description;
        this.status = Objects.requireNonNull(status, "TaskStatus cannot be null");
        this.dueDate = Objects.requireNonNull(dueDate, "DueDate cannot be null");
        this.createdAt = Objects.requireNonNull(createdAt, "CreatedAt cannot be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "UpdatedAt cannot be null");
    }

    /**
     * Factory method to create a new Task with validation
     */
    public static Task create(String title, String description, LocalDate dueDate) {
        TaskTitle taskTitle = TaskTitle.of(title);
        TaskId taskId = TaskId.generate();
        LocalDateTime now = LocalDateTime.now();

        return new Task(
            taskId,
            taskTitle,
            description,
            TaskStatus.PENDING,
            dueDate,
            now,
            now
        );
    }

    /**
     * Factory method to create a Task with all fields (used by repository)
     */
    public static Task create(TaskId id, String title, String description, TaskStatus status,
                             LocalDate dueDate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Task(id, TaskTitle.of(title), description, status, dueDate, createdAt, updatedAt);
    }

    /**
     * Create an updated version of this task
     */
    public Task update(String title, String description, TaskStatus status, LocalDate dueDate) {
        return new Task(
            this.id,
            title != null ? TaskTitle.of(title) : this.title,
            description,
            status != null ? status : this.status,
            dueDate != null ? dueDate : this.dueDate,
            this.createdAt,
            LocalDateTime.now()
        );
    }

    // Getters
    public TaskId getId() {
        return id;
    }

    public String getTitle() {
        return title.getValue();
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return Objects.equals(id, task.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title=" + title +
                ", status=" + status +
                ", dueDate=" + dueDate +
                '}';
    }
}
