package com.kanban.dto;

import com.kanban.entity.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record AddMemberRequest(
        @NotNull Long userId,
        @NotNull ProjectRole role
) {
}
