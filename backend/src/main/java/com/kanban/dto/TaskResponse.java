package com.kanban.dto;

import com.kanban.entity.TaskPriority;
import com.kanban.entity.TaskStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        Long projectId,
        String title,
        String description,
        Long assigneeId,
        String assigneeName,
        Long creatorId,
        TaskStatus status,
        TaskPriority priority,
        LocalDate startDate,
        LocalDate dueDate,
        LocalDateTime completedAt,
        boolean overdue,
        Instant createdAt
) {
}
