package com.ecoquestra.user.dto;

public record LeaderboardEntry(Long userId, String name, long resolvedReports) {
}
