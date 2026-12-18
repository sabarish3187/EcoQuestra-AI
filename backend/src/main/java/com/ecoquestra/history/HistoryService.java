package com.ecoquestra.history;

import com.ecoquestra.area.Area;
import com.ecoquestra.area.AreaRepository;
import com.ecoquestra.report.Report;
import com.ecoquestra.report.ReportRepository;
import com.ecoquestra.history.dto.HistoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import com.ecoquestra.common.BadRequestException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryService {
    private final ReportRepository reportRepository;
    private final AreaRepository areaRepository;

    public List<HistoryResponse> getHistory(String month) {
        YearMonth yearMonth;
        try {
            yearMonth = YearMonth.parse(month);
        } catch (DateTimeParseException ex) {
            throw new BadRequestException("Month must use yyyy-MM format");
        }
        Instant from = yearMonth.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant to = yearMonth.plusMonths(1).atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return reportRepository.findAll().stream()
                .filter(report -> !report.getCreatedAt().isBefore(from)
                        && report.getCreatedAt().isBefore(to))
                .map(this::toHistory)
                .toList();
    }

    public List<Report> getHistoryReports(String month) {
        YearMonth yearMonth;
        try {
            yearMonth = YearMonth.parse(month);
        } catch (DateTimeParseException ex) {
            throw new BadRequestException("Month must use yyyy-MM format");
        }
        Instant from = yearMonth.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant to = yearMonth.plusMonths(1).atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return reportRepository.findAll().stream()
                .filter(report -> !report.getCreatedAt().isBefore(from)
                        && report.getCreatedAt().isBefore(to))
                .toList();
    }

    private HistoryResponse toHistory(Report report) {
        String areaName = report.getAreaId() == null ? null
                : areaRepository.findById(report.getAreaId()).map(Area::getName).orElse(null);
        return new HistoryResponse(report.getId(), report.getCategory(), report.getDescription(),
                report.getStatus().name(), report.getPriorityLevel(), areaName,
                report.getCreatedAt(), report.getResolvedAt());
    }
}
