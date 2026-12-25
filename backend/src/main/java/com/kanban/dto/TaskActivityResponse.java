package com.kanban.dto;

import java.time.Instant;

public record TaskActivityResponse(
        Long id,
        String actorName,
        String action,
        String fromValue,
        String toValue,
        Instant createdAt
) {
}
