package com.ecoquestra.report.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateReportRequest(
        @NotNull Double gpsLat,
        @NotNull Double gpsLng,
        @NotNull Double pinLat,
        @NotNull Double pinLng,
        @NotBlank String category,
        @NotBlank String description
) {
}
