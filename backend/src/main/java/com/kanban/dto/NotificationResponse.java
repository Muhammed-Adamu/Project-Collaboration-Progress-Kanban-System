package com.kanban.dto;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        String message,
        Long projectId,
        boolean read,
        Instant createdAt
) {
}
