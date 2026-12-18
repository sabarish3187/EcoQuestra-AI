package com.ecoquestra.report;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByStatus(ReportStatus status);
    List<Report> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Report> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, ReportStatus status);

    @Query("""
            SELECT r FROM Report r
            WHERE r.visibleOnMap = true
              AND r.gpsLat BETWEEN :minLat AND :maxLat
              AND r.gpsLng BETWEEN :minLng AND :maxLng
            """)
    List<Report> findVisibleInBounds(@Param("minLat") double minLat,
                                     @Param("minLng") double minLng,
                                     @Param("maxLat") double maxLat,
                                     @Param("maxLng") double maxLng);

    @Query("""
            SELECT r FROM Report r
            WHERE (:area IS NULL OR r.areaId = :area)
              AND (:category IS NULL OR r.category = :category)
              AND (:from IS NULL OR r.createdAt >= :from)
              AND (:to IS NULL OR r.createdAt <= :to)
            """)
    List<Report> findAuthorityReports(@Param("area") Long area,
                                      @Param("category") String category,
                                      @Param("from") Instant from,
                                      @Param("to") Instant to);
}