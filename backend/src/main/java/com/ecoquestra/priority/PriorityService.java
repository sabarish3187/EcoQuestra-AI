package com.ecoquestra.priority;

import com.ecoquestra.area.GeoUtils;
import com.ecoquestra.report.Report;
import com.ecoquestra.report.ReportRepository;
import com.ecoquestra.report.ReportStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PriorityService {
    private final ReportRepository reportRepository;

    public void applyPriority(Report report) {
        double severity = Math.max(0.0, Math.min(100.0,
                report.getSeverity() == null ? 50.0 : report.getSeverity())) / 100.0;
        Set<Long> nearbyUserIds = new HashSet<>();
        if (report.getGpsLat() != null && report.getGpsLng() != null) {
            for (Report nearby : reportRepository.findAll()) {
                if (nearby.getId().equals(report.getId())
                        || nearby.getStatus() == ReportStatus.REJECTED
                        || nearby.getGpsLat() == null
                        || nearby.getGpsLng() == null) {
                    continue;
                }
                if (GeoUtils.haversineMeters(report.getGpsLat(), report.getGpsLng(),
                        nearby.getGpsLat(), nearby.getGpsLng()) <= 100.0) {
                    nearbyUserIds.add(nearby.getUserId());
                }
            }
        }

        double uniqueNearby = Math.min(nearbyUserIds.size(), 10);
        long ageDays = Math.max(0, Duration.between(report.getCreatedAt(), Instant.now()).toDays());
        double ageFactor = Math.min(ageDays, 14) / 14.0;
        int recurrence = report.getRecurrence() == null ? 0 : report.getRecurrence();
        double score = severity * 0.4
                + (uniqueNearby / 10.0) * 0.3
                + ageFactor * 0.2
                + Math.max(0.0, Math.min(recurrence, 1)) * 0.1;

        PriorityLevel level = score >= 0.7 ? PriorityLevel.CRITICAL
                : score >= 0.4 ? PriorityLevel.MODERATE : PriorityLevel.LOW;
        report.setPriorityScore(score);
        report.setPriorityLevel(level.name());
    }

    public double calculate(double severity, int uniqueNearbyReports, int ageDays, int recurrence) {
        double score = severity * 0.4
                + (Math.min(uniqueNearbyReports, 10) / 10.0) * 0.3
                + (Math.min(ageDays, 14) / 14.0) * 0.2
                + Math.max(0, Math.min(recurrence, 1)) * 0.1;
        return score;
    }

    public PriorityLevel levelFor(double score) {
        return score >= 0.7 ? PriorityLevel.CRITICAL
                : score >= 0.4 ? PriorityLevel.MODERATE : PriorityLevel.LOW;
    }
}
