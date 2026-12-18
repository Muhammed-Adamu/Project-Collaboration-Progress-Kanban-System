package com.kanban.controller;

import com.kanban.dto.HealthResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Liveness endpoint used to verify that the backend is running
 * and reachable from the frontend during development.
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse(
                "UP",
                "Project Collaboration & Progress Kanban System",
                "available"
        );
    }
}
