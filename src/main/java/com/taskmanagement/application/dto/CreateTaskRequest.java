package com.taskmanagement.application.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public class CreateTaskRequest {
    @NotBlank(message = "Title is mandatory")
    private String title;

    private String description;

    @NotBlank(message = "Status is mandatory")
    private String status;

    @Future(message = "Due date must be in the future")
    private LocalDate dueDate;

    public CreateTaskRequest() {
    }

    public CreateTaskRequest(String title, String description, String status, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.dueDate = dueDate;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}
