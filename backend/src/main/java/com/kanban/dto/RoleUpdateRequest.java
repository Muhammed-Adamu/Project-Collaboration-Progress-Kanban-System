package com.kanban.dto;

import com.kanban.entity.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record RoleUpdateRequest(@NotNull ProjectRole role) {
}
