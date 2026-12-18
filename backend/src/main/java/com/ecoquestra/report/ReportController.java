package com.ecoquestra.report;

import com.ecoquestra.report.dto.ReportResponse;
import com.ecoquestra.report.dto.MapMarkerResponse;
import com.ecoquestra.report.dto.UpdateReportRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/map")
    public List<MapMarkerResponse> map(
            @RequestParam double minLat,
            @RequestParam double minLng,
            @RequestParam double maxLat,
            @RequestParam double maxLng) {
        return reportService.mapMarkers(minLat, minLng, maxLat, maxLng);
    }

    @PostMapping(consumes = "multipart/form-data")
    public ReportResponse create(
            @AuthenticationPrincipal String email,
            @RequestParam("photo") MultipartFile photo,
            @RequestParam("gpsLat") double gpsLat,
            @RequestParam("gpsLng") double gpsLng,
            @RequestParam("pinLat") double pinLat,
            @RequestParam("pinLng") double pinLng,
            @RequestParam("category") String category,
            @RequestParam("description") String description) {
        return reportService.create(email, photo, gpsLat, gpsLng, pinLat, pinLng,
                category, description);
    }

    @PutMapping("/{id}")
    public ReportResponse update(@AuthenticationPrincipal String email,
                                 @PathVariable Long id,
                                 @Valid @RequestBody UpdateReportRequest request) {
        return reportService.update(email, id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@AuthenticationPrincipal String email, @PathVariable Long id) {
        reportService.delete(email, id);
    }

    @GetMapping("/mine")
    public List<ReportResponse> mine(@AuthenticationPrincipal String email,
                                     @RequestParam(required = false) ReportStatus status) {
        return reportService.mine(email, status);
    }

    @GetMapping
    public List<ReportResponse> authorityList(
            @AuthenticationPrincipal String email,
            @RequestParam(required = false) Long area,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) Double nearLat,
            @RequestParam(required = false) Double nearLng) {
        return reportService.authorityList(email, area, category, from, to, nearLat, nearLng);
    }

    @PostMapping("/{id}/start")
    public ReportResponse start(@AuthenticationPrincipal String email, @PathVariable Long id) {
        return reportService.startWork(email, id);
    }

    @PostMapping(value = "/{id}/resolve", consumes = "multipart/form-data")
    public ReportResponse resolve(@AuthenticationPrincipal String email,
                                  @PathVariable Long id,
                                  @RequestParam("photo") MultipartFile photo,
                                  @RequestParam("gpsLat") double gpsLat,
                                  @RequestParam("gpsLng") double gpsLng) throws IOException {
        return reportService.resolve(email, id, photo, gpsLat, gpsLng);
    }
}