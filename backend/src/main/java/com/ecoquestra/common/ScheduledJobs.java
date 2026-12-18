package com.ecoquestra.common;

import com.ecoquestra.report.Report;
import com.ecoquestra.report.ReportRepository;
import com.ecoquestra.report.ReportStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class ScheduledJobs {
    private final ReportRepository reportRepository;

    @Scheduled(fixedDelay = 300000)
    @Transactional
    public void hideResolvedReportsAfterTwentyFourHours() {
        Instant cutoff = Instant.now().minus(24, ChronoUnit.HOURS);
        for (Report report : reportRepository.findByStatus(ReportStatus.RESOLVED)) {
            if (report.isVisibleOnMap()
                    && report.getResolvedAt() != null
                    && report.getResolvedAt().isBefore(cutoff)) {
                report.setVisibleOnMap(false);
                reportRepository.save(report);
            }
        }
    }
}
