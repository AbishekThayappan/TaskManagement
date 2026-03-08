package com.taskmanagement.domain.model;

import java.util.Objects;

public class TaskTitle {
    private final String value;

    private TaskTitle(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("TaskTitle cannot be null or empty");
        }
        if (value.length() > 255) {
            throw new IllegalArgumentException("TaskTitle cannot exceed 255 characters");
        }
        this.value = value.trim();
    }

    public static TaskTitle of(String value) {
        return new TaskTitle(value);
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskTitle taskTitle = (TaskTitle) o;
        return Objects.equals(value, taskTitle.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
