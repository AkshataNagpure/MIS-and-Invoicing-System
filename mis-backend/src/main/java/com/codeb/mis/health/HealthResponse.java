package com.codeb.mis.health;

public record HealthResponse(String backendStatus, String databaseStatus, Long totalUserCount) {
}
