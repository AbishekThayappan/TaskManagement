package com.taskmanagement.infrastructure.repository;

import com.taskmanagement.domain.model.Task;
import com.taskmanagement.domain.model.TaskId;
import com.taskmanagement.domain.model.TaskStatus;
import com.taskmanagement.domain.repository.TaskRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@ConditionalOnProperty(name = "app.repository.type", havingValue = "memory", matchIfMissing = true)
public class InMemoryTaskRepository implements TaskRepository {

    private final ConcurrentHashMap<String, Task> tasks = new ConcurrentHashMap<>();

    @Override
    public Task create(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }
        String taskId = task.getId().getValue();
        if (tasks.containsKey(taskId)) {
            throw new IllegalArgumentException("Task with ID " + taskId + " already exists");
        }
        tasks.put(taskId, task);
        return task;
    }

    @Override
    public Optional<Task> findById(TaskId taskId) {
        if (taskId == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }
        return Optional.ofNullable(tasks.get(taskId.getValue()));
    }

    @Override
    public Task update(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }
        String taskId = task.getId().getValue();
        if (!tasks.containsKey(taskId)) {
            throw new IllegalArgumentException("Task with ID " + taskId + " not found");
        }
        tasks.put(taskId, task);
        return task;
    }

    @Override
    public void delete(TaskId taskId) {
        if (taskId == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }
        if (!tasks.containsKey(taskId.getValue())) {
            throw new IllegalArgumentException("Task with ID " + taskId.getValue() + " not found");
        }
        tasks.remove(taskId.getValue());
    }

    @Override
    public List<Task> findAll() {
        return tasks.values().stream()
                .sorted((t1, t2) -> t1.getDueDate().compareTo(t2.getDueDate()))
                .toList();
    }

    @Override
    public List<Task> findByStatus(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("TaskStatus cannot be null");
        }
        return tasks.values().stream()
                .filter(task -> task.getStatus() == status)
                .sorted((t1, t2) -> t1.getDueDate().compareTo(t2.getDueDate()))
                .toList();
    }

    @Override
    public boolean existsById(TaskId taskId) {
        if (taskId == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }
        return tasks.containsKey(taskId.getValue());
    }
}

