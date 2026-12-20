package com.kanban.dto;

import com.kanban.entity.ProjectRole;
import java.time.Instant;

public record ProjectMemberResponse(
        Long id,
        Long userId,
        String username,
        String realName,
        ProjectRole role,
        Instant joinedAt
) {
}
