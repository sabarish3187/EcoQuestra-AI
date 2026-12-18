package com.ecoquestra.media;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReportMediaRepository extends JpaRepository<ReportMedia, Long> {
    Optional<ReportMedia> findFirstByReportIdAndTypeOrderByCapturedAtDesc(Long reportId, MediaType type);
}
