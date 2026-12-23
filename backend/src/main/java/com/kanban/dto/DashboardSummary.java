package com.kanban.dto;

public record DashboardSummary(
        long activeProjects,
        long openTasks,
        long completedTasks,
        long overdueTasks
) {
}
