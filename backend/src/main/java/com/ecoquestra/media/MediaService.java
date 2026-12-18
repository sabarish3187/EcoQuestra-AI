package com.ecoquestra.media;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class MediaService {
    private final StorageService storageService;
    private final ReportMediaRepository reportMediaRepository;
    private final AiClient aiClient;

    public ReportMedia store(Long reportId, MultipartFile photo, MediaType type,
                             double lat, double lng) throws IOException {
        String originalUrl = storageService.store(photo, "original/reports/" + reportId);
        String blurredUrl = aiClient.blurImage(originalUrl);
        ReportMedia media = ReportMedia.builder()
                .reportId(reportId)
                .type(type)
                .originalUrl(originalUrl)
                .blurredUrl(blurredUrl)
                .capturedAt(Instant.now())
                .gpsLat(lat)
                .gpsLng(lng)
                .build();
        return reportMediaRepository.save(media);
    }

    public String getPublicBlurredUrl(Long reportId) {
        return reportMediaRepository
                .findFirstByReportIdAndTypeOrderByCapturedAtDesc(reportId, MediaType.AFTER)
                .map(ReportMedia::getBlurredUrl)
                .or(() -> reportMediaRepository
                        .findFirstByReportIdAndTypeOrderByCapturedAtDesc(reportId, MediaType.BEFORE)
                        .map(ReportMedia::getBlurredUrl))
                .orElse(null);
    }

    public int getSeverity(String originalUrl) {
        return aiClient.severityEstimate(originalUrl);
    }
}
