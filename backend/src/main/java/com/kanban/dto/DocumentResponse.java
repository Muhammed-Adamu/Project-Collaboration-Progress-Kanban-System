package com.kanban.dto;

import java.time.Instant;

public record DocumentResponse(
        Long id,
        Long uploaderId,
        String fileName,
        long fileSize,
        String category,
        String uploaderName,
        Instant uploadedAt
) {
}
