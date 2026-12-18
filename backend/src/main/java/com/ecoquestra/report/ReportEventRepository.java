package com.ecoquestra.report;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportEventRepository extends JpaRepository<ReportEvent, Long> {
    List<ReportEvent> findByReportIdOrderByCreatedAtDesc(Long reportId);
}
