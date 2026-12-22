package com.kanban.repository;

import com.kanban.entity.Task;
import com.kanban.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectIdOrderByCreatedAtAsc(Long projectId);

    long countByProjectIdAndStatus(Long projectId, TaskStatus status);

    List<Task> findByAssigneeIdOrderByDueDateAsc(Long assigneeId);
}
