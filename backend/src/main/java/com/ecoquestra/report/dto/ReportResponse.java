package com.ecoquestra.report.dto;

import java.time.Instant;

public record ReportResponse(Long id, Long areaId, String category, String description,
                             double gpsLat, double gpsLng, double pinLat, double pinLng,
                             String status, String priorityLevel, Double priorityScore,
                             String blurredImageUrl, Instant createdAt, Instant resolvedAt) {
}
