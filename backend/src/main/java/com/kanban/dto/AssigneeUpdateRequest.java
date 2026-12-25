package com.kanban.dto;

import jakarta.validation.constraints.NotNull;

public record AssigneeUpdateRequest(@NotNull Long assigneeId) {
}
