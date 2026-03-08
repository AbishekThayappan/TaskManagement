package com.taskmanagement.infrastructure.persistence;

import com.taskmanagement.domain.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskJpaRepository extends JpaRepository<TaskJpaEntity, String> {

    /**
     * Find all tasks by status
     */
    List<TaskJpaEntity> findByStatus(TaskStatus status);

    /**
     * Find all tasks sorted by due date
     */
    List<TaskJpaEntity> findAllByOrderByDueDateAsc();

    /**
     * Find all tasks by status sorted by due date
     */
    List<TaskJpaEntity> findByStatusOrderByDueDateAsc(TaskStatus status);
}
