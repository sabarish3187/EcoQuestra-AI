package com.ecoquestra.report.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateReportRequest(@NotBlank String category, @NotBlank String description) {
}
