package com.kanban.dto;

import java.util.List;
import java.util.Map;

public record ProjectStatsResponse(
        double completionRate,
        Map<String, Long> statusCounts,
        List<MemberWorkload> workload
) {
}
