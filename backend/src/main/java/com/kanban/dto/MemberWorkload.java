package com.kanban.dto;

public record MemberWorkload(
        Long userId,
        String userName,
        long totalTasks,
        long completedTasks
) {
}
