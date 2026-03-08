package com.taskmanagement.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class TaskTest {

    @Test
    public void testTaskCreation() {
        LocalDate dueDate = LocalDate.now().plusDays(5);
        Task task = Task.create("My Task", "Description", dueDate);

        assertNotNull(task.getId());
        assertEquals("My Task", task.getTitle());
        assertEquals("Description", task.getDescription());
        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals(dueDate, task.getDueDate());
        assertNotNull(task.getCreatedAt());
        assertNotNull(task.getUpdatedAt());
    }

    @Test
    public void testTaskCreationWithoutDescription() {
        LocalDate dueDate = LocalDate.now().plusDays(5);
        Task task = Task.create("My Task", null, dueDate);

        assertEquals("My Task", task.getTitle());
        assertNull(task.getDescription());
    }

    @Test
    public void testTaskWithAllFields() {
        TaskId id = TaskId.generate();
        LocalDate dueDate = LocalDate.now().plusDays(5);
        LocalDateTime now = LocalDateTime.now();

        Task task = Task.create(id, "My Task", "Description", TaskStatus.IN_PROGRESS, dueDate, now, now);

        assertEquals(id, task.getId());
        assertEquals("My Task", task.getTitle());
        assertEquals("Description", task.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals(dueDate, task.getDueDate());
    }

    @Test
    public void testTaskUpdateTitle() {
        Task task = Task.create("Original", "Description", LocalDate.now().plusDays(5));
        Task updated = task.update("Updated", null, null, null);

        assertEquals("Updated", updated.getTitle());
        assertEquals("Original", task.getTitle());
    }

    @Test
    public void testTaskUpdateStatus() {
        Task task = Task.create("Task", "Description", LocalDate.now().plusDays(5));
        Task updated = task.update(null, null, TaskStatus.DONE, null);

        assertEquals(TaskStatus.DONE, updated.getStatus());
        assertEquals(TaskStatus.PENDING, task.getStatus());
    }

    @Test
    public void testTaskUpdatePreservesCreatedAt() throws InterruptedException {
        Task task = Task.create("Task", "Description", LocalDate.now().plusDays(5));
        LocalDateTime originalCreatedAt = task.getCreatedAt();

        Thread.sleep(10); // Ensure updatedAt is different from createdAt
        Task updated = task.update("Updated", null, null, null);

        assertEquals(originalCreatedAt, updated.getCreatedAt());
        assertTrue(updated.getUpdatedAt().isAfter(originalCreatedAt) || updated.getUpdatedAt().isEqual(originalCreatedAt));
    }

    @Test
    public void testTaskEquality() {
        TaskId id = TaskId.generate();
        LocalDateTime now = LocalDateTime.now();
        LocalDate dueDate = LocalDate.now().plusDays(5);

        Task task1 = Task.create(id, "Task", "Desc", TaskStatus.PENDING, dueDate, now, now);
        Task task2 = Task.create(id, "Different Title", "Desc", TaskStatus.PENDING, dueDate, now, now);

        assertEquals(task1, task2); // Equality is based on ID only
    }

    @Test
    public void testTaskInequality() {
        LocalDate dueDate = LocalDate.now().plusDays(5);
        Task task1 = Task.create("Task1", "Desc", dueDate);
        Task task2 = Task.create("Task2", "Desc", dueDate);

        assertNotEquals(task1, task2);
    }

    @Test
    public void testTaskChangeDescription() {
        Task task = Task.create("Task", "Original Description", LocalDate.now().plusDays(5));
        Task updated = task.update(null, "New Description", null, null);

        assertEquals("New Description", updated.getDescription());
        assertEquals("Original Description", task.getDescription());
    }

    @Test
    public void testTaskChangeDueDate() {
        LocalDate originalDate = LocalDate.now().plusDays(5);
        LocalDate newDate = LocalDate.now().plusDays(10);

        Task task = Task.create("Task", "Desc", originalDate);
        Task updated = task.update(null, null, null, newDate);

        assertEquals(newDate, updated.getDueDate());
        assertEquals(originalDate, task.getDueDate());
    }
}
