package com.taskmanagement.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TaskIdTest {

    @Test
    public void testTaskIdGeneration() {
        TaskId taskId = TaskId.generate();
        assertNotNull(taskId);
        assertNotNull(taskId.getValue());
        assertFalse(taskId.getValue().isBlank());
    }

    @Test
    public void testTaskIdOf() {
        String value = "test-id-123";
        TaskId taskId = TaskId.of(value);
        assertEquals(value, taskId.getValue());
    }

    @Test
    public void testTaskIdOfThrowsExceptionForNull() {
        assertThrows(IllegalArgumentException.class, () -> TaskId.of(null));
    }

    @Test
    public void testTaskIdOfThrowsExceptionForEmpty() {
        assertThrows(IllegalArgumentException.class, () -> TaskId.of(""));
    }

    @Test
    public void testTaskIdOfThrowsExceptionForBlank() {
        assertThrows(IllegalArgumentException.class, () -> TaskId.of("   "));
    }

    @Test
    public void testTaskIdEquality() {
        String value = "test-id-123";
        TaskId taskId1 = TaskId.of(value);
        TaskId taskId2 = TaskId.of(value);
        assertEquals(taskId1, taskId2);
    }

    @Test
    public void testTaskIdInequality() {
        TaskId taskId1 = TaskId.of("test-id-1");
        TaskId taskId2 = TaskId.of("test-id-2");
        assertNotEquals(taskId1, taskId2);
    }

    @Test
    public void testTaskIdHashCode() {
        String value = "test-id-123";
        TaskId taskId1 = TaskId.of(value);
        TaskId taskId2 = TaskId.of(value);
        assertEquals(taskId1.hashCode(), taskId2.hashCode());
    }
}
