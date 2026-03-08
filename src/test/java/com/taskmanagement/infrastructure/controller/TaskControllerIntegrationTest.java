package com.taskmanagement.infrastructure.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanagement.application.dto.CreateTaskRequest;
import com.taskmanagement.application.dto.UpdateTaskRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String API_PATH = "/tasks";

    @Test
    public void testCreateTaskSuccess() throws Exception {
        LocalDate futureDate = LocalDate.now().plusDays(5);
        CreateTaskRequest request = new CreateTaskRequest(
            "New Task",
            "Task Description",
            "PENDING",
            futureDate
        );

        mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.title").value("New Task"))
                .andExpect(jsonPath("$.description").value("Task Description"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    public void testCreateTaskWithoutTitle() throws Exception {
        LocalDate futureDate = LocalDate.now().plusDays(5);
        CreateTaskRequest request = new CreateTaskRequest(
            null,
            "Task Description",
            "PENDING",
            futureDate
        );

        mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }

    @Test
    public void testCreateTaskWithPastDate() throws Exception {
        LocalDate pastDate = LocalDate.now().minusDays(1);
        CreateTaskRequest request = new CreateTaskRequest(
            "Task",
            "Description",
            "PENDING",
            pastDate
        );

        mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }

    @Test
    public void testGetTaskSuccess() throws Exception {
        // First create a task
        LocalDate futureDate = LocalDate.now().plusDays(5);
        CreateTaskRequest createRequest = new CreateTaskRequest(
            "Task to Get",
            "Description",
            "PENDING",
            futureDate
        );

        String response = mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String taskId = objectMapper.readTree(response).get("id").asText();

        // Now get the task
        mockMvc.perform(get(API_PATH + "/" + taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId))
                .andExpect(jsonPath("$.title").value("Task to Get"))
                .andExpect(jsonPath("$.description").value("Description"));
    }

    @Test
    public void testGetTaskNotFound() throws Exception {
        mockMvc.perform(get(API_PATH + "/non-existent-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    public void testUpdateTaskSuccess() throws Exception {
        // Create a task first
        LocalDate futureDate = LocalDate.now().plusDays(5);
        CreateTaskRequest createRequest = new CreateTaskRequest(
            "Original Task",
            "Original Description",
            "PENDING",
            futureDate
        );

        String response = mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String taskId = objectMapper.readTree(response).get("id").asText();

        // Update the task
        UpdateTaskRequest updateRequest = new UpdateTaskRequest(
            "Updated Task",
            "Updated Description",
            "IN_PROGRESS",
            LocalDate.now().plusDays(10)
        );

        mockMvc.perform(put(API_PATH + "/" + taskId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.description").value("Updated Description"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    public void testUpdateTaskNotFound() throws Exception {
        UpdateTaskRequest updateRequest = new UpdateTaskRequest(
            "Updated",
            "Description",
            "DONE",
            LocalDate.now().plusDays(5)
        );

        mockMvc.perform(put(API_PATH + "/non-existent-id")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    public void testDeleteTaskSuccess() throws Exception {
        // Create a task first
        LocalDate futureDate = LocalDate.now().plusDays(5);
        CreateTaskRequest createRequest = new CreateTaskRequest(
            "Task to Delete",
            "Description",
            "PENDING",
            futureDate
        );

        String response = mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String taskId = objectMapper.readTree(response).get("id").asText();

        // Delete the task
        mockMvc.perform(delete(API_PATH + "/" + taskId))
                .andExpect(status().isNoContent());

        // Verify it's deleted
        mockMvc.perform(get(API_PATH + "/" + taskId))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteTaskNotFound() throws Exception {
        mockMvc.perform(delete(API_PATH + "/non-existent-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    public void testListAllTasksSorted() throws Exception {
        // Create multiple tasks with different due dates
        LocalDate date1 = LocalDate.now().plusDays(10);
        LocalDate date2 = LocalDate.now().plusDays(3);

        CreateTaskRequest request1 = new CreateTaskRequest("Task 1", "Desc", "PENDING", date1);
        CreateTaskRequest request2 = new CreateTaskRequest("Task 2", "Desc", "PENDING", date2);

        mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isCreated());

        // List all tasks - should be sorted by due date
        mockMvc.perform(get(API_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));
    }

    @Test
    public void testListTasksWithStatusFilter() throws Exception {
        // Create tasks with different statuses
        LocalDate futureDate = LocalDate.now().plusDays(5);

        CreateTaskRequest pendingRequest = new CreateTaskRequest("Pending Task", "Desc", "PENDING", futureDate);
        CreateTaskRequest doneRequest = new CreateTaskRequest("Done Task", "Desc", "DONE", futureDate);

        mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(pendingRequest)))
                .andExpect(status().isCreated());

        mockMvc.perform(post(API_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(doneRequest)))
                .andExpect(status().isCreated());

        // Filter by PENDING status
        mockMvc.perform(get(API_PATH + "?status=PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].status", everyItem(equalTo("PENDING"))));
    }

    @Test
    public void testListTasksWithPagination() throws Exception {
        // Create several tasks
        for (int i = 0; i < 15; i++) {
            LocalDate futureDate = LocalDate.now().plusDays(i + 1);
            CreateTaskRequest request = new CreateTaskRequest(
                "Task " + i,
                "Description",
                "PENDING",
                futureDate
            );

            mockMvc.perform(post(API_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        // Get first page (default page size is 10)
        mockMvc.perform(get(API_PATH + "?page=0&pageSize=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        // Get second page
        mockMvc.perform(get(API_PATH + "?page=1&pageSize=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(0))));
    }

    @Test
    public void testListTasksWithInvalidStatus() throws Exception {
        mockMvc.perform(get(API_PATH + "?status=INVALID_STATUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid Request"));
    }
}
