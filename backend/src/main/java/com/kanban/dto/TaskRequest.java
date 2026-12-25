package com.kanban.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.kanban.entity.TaskPriority;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 2000) String description,
        @NotNull Long assigneeId,
        TaskPriority priority,
        @NotNull LocalDate startDate,
        @NotNull LocalDate dueDate
) {
}
