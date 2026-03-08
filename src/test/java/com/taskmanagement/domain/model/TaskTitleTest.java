package com.taskmanagement.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TaskTitleTest {

    @Test
    public void testTaskTitleOf() {
        String title = "My Task";
        TaskTitle taskTitle = TaskTitle.of(title);
        assertEquals(title, taskTitle.getValue());
    }

    @Test
    public void testTaskTitleOfThrowsExceptionForNull() {
        assertThrows(IllegalArgumentException.class, () -> TaskTitle.of(null));
    }

    @Test
    public void testTaskTitleOfThrowsExceptionForEmpty() {
        assertThrows(IllegalArgumentException.class, () -> TaskTitle.of(""));
    }

    @Test
    public void testTaskTitleOfThrowsExceptionForBlank() {
        assertThrows(IllegalArgumentException.class, () -> TaskTitle.of("   "));
    }

    @Test
    public void testTaskTitleTrimsWhitespace() {
        String title = "  My Task  ";
        TaskTitle taskTitle = TaskTitle.of(title);
        assertEquals("My Task", taskTitle.getValue());
    }

    @Test
    public void testTaskTitleThrowsExceptionForTooLong() {
        String longTitle = "a".repeat(256);
        assertThrows(IllegalArgumentException.class, () -> TaskTitle.of(longTitle));
    }

    @Test
    public void testTaskTitleAcceptsMaxLength() {
        String maxTitle = "a".repeat(255);
        TaskTitle taskTitle = TaskTitle.of(maxTitle);
        assertEquals(maxTitle, taskTitle.getValue());
    }

    @Test
    public void testTaskTitleEquality() {
        TaskTitle title1 = TaskTitle.of("My Task");
        TaskTitle title2 = TaskTitle.of("My Task");
        assertEquals(title1, title2);
    }

    @Test
    public void testTaskTitleInequality() {
        TaskTitle title1 = TaskTitle.of("Task 1");
        TaskTitle title2 = TaskTitle.of("Task 2");
        assertNotEquals(title1, title2);
    }
}
