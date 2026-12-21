package com.kanban.dto;

import java.time.Instant;

public record FeedbackResponse(
        Long id,
        Long projectId,
        Long advisorId,
        String advisorName,
        String content,
        Instant createdAt
) {
}
