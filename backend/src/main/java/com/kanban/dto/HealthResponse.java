package com.kanban.dto;

/**
 * Payload returned by the health-check endpoint.
 */
public record HealthResponse(String status, String application, String api) {
}
