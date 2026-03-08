package com.taskmanagement.infrastructure.repository;

import com.taskmanagement.domain.model.Task;
import com.taskmanagement.domain.model.TaskId;
import com.taskmanagement.domain.model.TaskStatus;
import com.taskmanagement.domain.repository.TaskRepository;
import com.taskmanagement.infrastructure.persistence.TaskJpaEntity;
import com.taskmanagement.infrastructure.persistence.TaskJpaRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@ConditionalOnProperty(name = "app.repository.type", havingValue = "mysql", matchIfMissing = false)
public class MySQLTaskRepository implements TaskRepository {

    private final TaskJpaRepository taskJpaRepository;

    public MySQLTaskRepository(TaskJpaRepository taskJpaRepository) {
        this.taskJpaRepository = taskJpaRepository;
    }

    @Override
    public Task create(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }

        TaskJpaEntity entity = TaskJpaEntity.fromDomain(task);
        TaskJpaEntity savedEntity = taskJpaRepository.save(entity);
        return savedEntity.toDomain();
    }

    @Override
    public Optional<Task> findById(TaskId taskId) {
        if (taskId == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }

        return taskJpaRepository.findById(taskId.getValue())
            .map(TaskJpaEntity::toDomain);
    }

    @Override
    public Task update(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }

        if (!taskJpaRepository.existsById(task.getId().getValue())) {
            throw new IllegalArgumentException("Task with ID " + task.getId().getValue() + " not found");
        }

        TaskJpaEntity entity = TaskJpaEntity.fromDomain(task);
        TaskJpaEntity updatedEntity = taskJpaRepository.save(entity);
        return updatedEntity.toDomain();
    }

    @Override
    public void delete(TaskId taskId) {
        if (taskId == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }

        if (!taskJpaRepository.existsById(taskId.getValue())) {
            throw new IllegalArgumentException("Task with ID " + taskId.getValue() + " not found");
        }

        taskJpaRepository.deleteById(taskId.getValue());
    }

    @Override
    public List<Task> findAll() {
        return taskJpaRepository.findAllByOrderByDueDateAsc()
            .stream()
            .map(TaskJpaEntity::toDomain)
            .toList();
    }

    @Override
    public List<Task> findByStatus(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("TaskStatus cannot be null");
        }

        return taskJpaRepository.findByStatusOrderByDueDateAsc(status)
            .stream()
            .map(TaskJpaEntity::toDomain)
            .toList();
    }

    @Override
    public boolean existsById(TaskId taskId) {
        if (taskId == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }

        return taskJpaRepository.existsById(taskId.getValue());
    }
}
