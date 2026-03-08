package com.taskmanagement.domain.service;

import com.taskmanagement.domain.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class TaskDomainServiceTest {

    private TaskDomainService taskDomainService;

    @BeforeEach
    public void setUp() {
        taskDomainService = new TaskDomainService();
    }

    @Test
    public void testValidateTaskCreationWithValidData() {
        assertDoesNotThrow(() -> {
            taskDomainService.validateTaskCreation("Valid Title", LocalDate.now().plusDays(5));
        });
    }

    @Test
    public void testValidateTaskCreationThrowsExceptionForNullTitle() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskDomainService.validateTaskCreation(null, LocalDate.now().plusDays(5));
        });
    }

    @Test
    public void testValidateTaskCreationThrowsExceptionForEmptyTitle() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskDomainService.validateTaskCreation("", LocalDate.now().plusDays(5));
        });
    }

    @Test
    public void testValidateTaskCreationThrowsExceptionForBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskDomainService.validateTaskCreation("   ", LocalDate.now().plusDays(5));
        });
    }

    @Test
    public void testValidateTaskCreationThrowsExceptionForNullDueDate() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskDomainService.validateTaskCreation("Valid Title", null);
        });
    }

    @Test
    public void testValidateDueDateThrowsExceptionForPastDate() {
        LocalDate pastDate = LocalDate.now().minusDays(1);
        assertThrows(IllegalArgumentException.class, () -> {
            taskDomainService.validateDueDate(pastDate);
        });
    }

    @Test
    public void testValidateDueDateAcceptsCurrentDate() {
        assertDoesNotThrow(() -> {
            taskDomainService.validateDueDate(LocalDate.now());
        });
    }

    @Test
    public void testValidateDueDateAcceptsFutureDate() {
        assertDoesNotThrow(() -> {
            taskDomainService.validateDueDate(LocalDate.now().plusDays(1));
        });
    }

    @Test
    public void testCreateTaskValidatesAndCreates() {
        LocalDate futureDate = LocalDate.now().plusDays(5);
        Task task = taskDomainService.createTask("My Task", "Description", futureDate);

        assertNotNull(task);
        assertEquals("My Task", task.getTitle());
        assertEquals("Description", task.getDescription());
        assertEquals(futureDate, task.getDueDate());
    }

    @Test
    public void testCreateTaskThrowsExceptionForPastDate() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskDomainService.createTask("Task", "Desc", LocalDate.now().minusDays(1));
        });
    }

    @Test
    public void testValidateTaskId() {
        assertDoesNotThrow(() -> {
            taskDomainService.validateTaskId("valid-id");
        });
    }

    @Test
    public void testValidateTaskIdThrowsExceptionForNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskDomainService.validateTaskId(null);
        });
    }

    @Test
    public void testValidateTaskIdThrowsExceptionForEmpty() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskDomainService.validateTaskId("");
        });
    }

    @Test
    public void testGenerateTaskId() {
        var taskId = taskDomainService.generateTaskId();
        assertNotNull(taskId);
        assertNotNull(taskId.getValue());
    }
}
