package com.kanban.dto;

import com.kanban.entity.TaskStatus;

import java.time.LocalDate;

public record MyTaskResponse(
        Long id,
        Long projectId,
        String projectName,
        String title,
        TaskStatus status,
        LocalDate dueDate,
        boolean overdue
) {
}
