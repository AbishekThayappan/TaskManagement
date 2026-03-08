package com.taskmanagement.infrastructure.repository;

import com.taskmanagement.domain.model.Task;
import com.taskmanagement.domain.model.TaskId;
import com.taskmanagement.domain.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryTaskRepositoryTest {

    private InMemoryTaskRepository repository;

    @BeforeEach
    public void setUp() {
        repository = new InMemoryTaskRepository();
    }

    @Test
    public void testCreateTask() {
        Task task = Task.create("Task 1", "Description", LocalDate.now().plusDays(5));
        Task created = repository.create(task);

        assertNotNull(created);
        assertEquals(task.getId(), created.getId());
        assertEquals("Task 1", created.getTitle());
    }

    @Test
    public void testCreateTaskThrowsExceptionForNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            repository.create(null);
        });
    }

    @Test
    public void testCreateTaskThrowsExceptionForDuplicateId() {
        Task task = Task.create("Task 1", "Description", LocalDate.now().plusDays(5));
        repository.create(task);

        Task duplicate = Task.create(task.getId(), "Task 2", "Desc", TaskStatus.PENDING,
                                      LocalDate.now().plusDays(3), task.getCreatedAt(), task.getUpdatedAt());

        assertThrows(IllegalArgumentException.class, () -> {
            repository.create(duplicate);
        });
    }

    @Test
    public void testFindByIdReturnsTask() {
        Task task = Task.create("Task 1", "Description", LocalDate.now().plusDays(5));
        repository.create(task);

        Optional<Task> found = repository.findById(task.getId());

        assertTrue(found.isPresent());
        assertEquals("Task 1", found.get().getTitle());
    }

    @Test
    public void testFindByIdReturnsEmptyForNonExistent() {
        TaskId taskId = TaskId.of("non-existent");
        Optional<Task> found = repository.findById(taskId);

        assertTrue(found.isEmpty());
    }

    @Test
    public void testUpdateTask() {
        Task task = Task.create("Original", "Description", LocalDate.now().plusDays(5));
        repository.create(task);

        Task updated = task.update("Updated", null, null, null);
        Task result = repository.update(updated);

        assertEquals("Updated", result.getTitle());
    }

    @Test
    public void testUpdateNonExistentTaskThrowsException() {
        Task task = Task.create("Task", "Description", LocalDate.now().plusDays(5));

        assertThrows(IllegalArgumentException.class, () -> {
            repository.update(task);
        });
    }

    @Test
    public void testDeleteTask() {
        Task task = Task.create("Task 1", "Description", LocalDate.now().plusDays(5));
        repository.create(task);

        repository.delete(task.getId());

        assertTrue(repository.findById(task.getId()).isEmpty());
    }

    @Test
    public void testDeleteNonExistentTaskThrowsException() {
        TaskId taskId = TaskId.of("non-existent");

        assertThrows(IllegalArgumentException.class, () -> {
            repository.delete(taskId);
        });
    }

    @Test
    public void testFindAllReturnsSortedByDueDate() {
        LocalDate date1 = LocalDate.now().plusDays(10);
        LocalDate date2 = LocalDate.now().plusDays(3);
        LocalDate date3 = LocalDate.now().plusDays(7);

        Task task1 = Task.create("Task 1", "Desc", date1);
        Task task2 = Task.create("Task 2", "Desc", date2);
        Task task3 = Task.create("Task 3", "Desc", date3);

        repository.create(task1);
        repository.create(task2);
        repository.create(task3);

        List<Task> tasks = repository.findAll();

        assertEquals(3, tasks.size());
        assertEquals(date2, tasks.get(0).getDueDate());
        assertEquals(date3, tasks.get(1).getDueDate());
        assertEquals(date1, tasks.get(2).getDueDate());
    }

    @Test
    public void testFindByStatusReturnsFilteredTasks() {
        Task task1 = Task.create("Task 1", "Desc", LocalDate.now().plusDays(5));
        Task task2 = Task.create("Task 2", "Desc", LocalDate.now().plusDays(5));
        Task task3 = Task.create("Task 3", "Desc", LocalDate.now().plusDays(5));

        repository.create(task1);
        repository.create(task2);
        Task task2Updated = task2.update(null, null, TaskStatus.DONE, null);
        repository.update(task2Updated);
        repository.create(task3);

        List<Task> pendingTasks = repository.findByStatus(TaskStatus.PENDING);

        assertEquals(2, pendingTasks.size());
        assertTrue(pendingTasks.stream().allMatch(t -> t.getStatus() == TaskStatus.PENDING));
    }

    @Test
    public void testExistsById() {
        Task task = Task.create("Task 1", "Description", LocalDate.now().plusDays(5));
        repository.create(task);

        assertTrue(repository.existsById(task.getId()));
        assertFalse(repository.existsById(TaskId.of("non-existent")));
    }
}
