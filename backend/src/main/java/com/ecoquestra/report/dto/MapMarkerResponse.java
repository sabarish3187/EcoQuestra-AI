package com.ecoquestra.report.dto;

public record MapMarkerResponse(Long id, Double lat, Double lng, String category,
                                String status, String priorityLevel, String blurredImageUrl) {
}
