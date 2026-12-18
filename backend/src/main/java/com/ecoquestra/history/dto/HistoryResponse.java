package com.ecoquestra.history.dto;

import java.time.Instant;

public record HistoryResponse(Long id, String category, String description, String status,
                              String priorityLevel, String areaName, Instant createdAt,
                              Instant resolvedAt) {
}
