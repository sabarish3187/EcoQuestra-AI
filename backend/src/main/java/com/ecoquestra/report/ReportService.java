package com.ecoquestra.report;

import com.ecoquestra.area.Area;
import com.ecoquestra.area.AreaRepository;
import com.ecoquestra.area.GeoUtils;
import com.ecoquestra.common.BadRequestException;
import com.ecoquestra.common.ForbiddenException;
import com.ecoquestra.common.NotFoundException;
import com.ecoquestra.media.MediaService;
import com.ecoquestra.media.MediaType;
import com.ecoquestra.priority.PriorityService;
import com.ecoquestra.realtime.ReportEventPublisher;
import com.ecoquestra.team.Assignment;
import com.ecoquestra.team.AssignmentRepository;
import com.ecoquestra.team.Team;
import com.ecoquestra.team.TeamRepository;
import com.ecoquestra.report.dto.MapMarkerResponse;
import com.ecoquestra.report.dto.ReportResponse;
import com.ecoquestra.report.dto.UpdateReportRequest;
import com.ecoquestra.user.Role;
import com.ecoquestra.user.User;
import com.ecoquestra.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final AreaRepository areaRepository;
    private final MediaService mediaService;
    private final ReportEventRepository reportEventRepository;
    private final ReportEventPublisher reportEventPublisher;
    private final PriorityService priorityService;
    private final AssignmentRepository assignmentRepository;
    private final TeamRepository teamRepository;

    @Transactional
    public ReportResponse create(String email, MultipartFile photo, double gpsLat, double gpsLng,
                                 double pinLat, double pinLng, String category, String description) {
        if (photo == null || photo.isEmpty()) {
            throw new BadRequestException("A live-camera photo is required");
        }
        GeoUtils.validateChennaiCoordinates(gpsLat, gpsLng, "GPS");
        GeoUtils.validateChennaiCoordinates(pinLat, pinLng, "Pin");
        if (GeoUtils.haversineMeters(gpsLat, gpsLng, pinLat, pinLng) > 100.0) {
            throw new BadRequestException("The pin must be within 100 metres of the GPS point");
        }

        User citizen = getUser(email);
        Report report = Report.builder()
                .userId(citizen.getId())
                .category(category.trim())
                .description(description.trim())
                .gpsLat(gpsLat)
                .gpsLng(gpsLng)
                .pinLat(pinLat)
                .pinLng(pinLng)
                .areaId(findNearestArea(gpsLat, gpsLng).getId())
                .status(ReportStatus.REPORTED)
                .visibleOnMap(true)
                .createdAt(Instant.now())
                .build();
        report = reportRepository.save(report);

        var media = mediaService.store(report.getId(), photo, MediaType.BEFORE, gpsLat, gpsLng);
        report.setSeverity(mediaService.getSeverity(media.getOriginalUrl()));
        report.setRecurrence(0);
        priorityService.applyPriority(report);
        report = reportRepository.save(report);
        writeEvent(report, citizen.getId(), "REPORTED", "Report submitted");
        return toResponse(report, media.getBlurredUrl());
    }

    @Transactional
    public ReportResponse update(String email, Long id, UpdateReportRequest request) {
        Report report = getRequiredReport(id);
        User owner = getUser(email);
        if (!report.getUserId().equals(owner.getId())) {
            throw new ForbiddenException("Only the report owner may edit this report");
        }
        if (report.getStatus() == ReportStatus.IN_PROGRESS
                || report.getStatus() == ReportStatus.RESOLVED
                || report.getStatus() == ReportStatus.REJECTED) {
            throw new BadRequestException("This report can no longer be edited");
        }
        report.setCategory(request.category().trim());
        report.setDescription(request.description().trim());
        report = reportRepository.save(report);
        return toResponse(report, mediaService.getPublicBlurredUrl(report.getId()));
    }

    @Transactional
    public void delete(String email, Long id) {
        Report report = getRequiredReport(id);
        User owner = getUser(email);
        if (!report.getUserId().equals(owner.getId())) {
            throw new ForbiddenException("Only the report owner may delete this report");
        }
        if (report.getStatus() == ReportStatus.IN_PROGRESS
                || report.getStatus() == ReportStatus.RESOLVED
                || report.getStatus() == ReportStatus.REJECTED) {
            throw new BadRequestException("This report can no longer be deleted");
        }
        reportRepository.delete(report);
    }

    public List<MapMarkerResponse> mapMarkers(double minLat, double minLng,
                                              double maxLat, double maxLng) {
        if (!GeoUtils.isWithinChennai(minLat, minLng)
                || !GeoUtils.isWithinChennai(maxLat, maxLng)) {
            throw new BadRequestException("Map bounds must be inside Chennai");
        }
        return reportRepository.findVisibleInBounds(minLat, minLng, maxLat, maxLng).stream()
                .map(report -> new MapMarkerResponse(
                        report.getId(), report.getGpsLat(), report.getGpsLng(),
                        report.getCategory(), report.getStatus().name(), report.getPriorityLevel(),
                        mediaService.getPublicBlurredUrl(report.getId())))
                .toList();
    }

    public List<ReportResponse> mine(String email, ReportStatus status) {
        User citizen = getUser(email);
        List<Report> reports = status == null
                ? reportRepository.findByUserIdOrderByCreatedAtDesc(citizen.getId())
                : reportRepository.findByUserIdAndStatusOrderByCreatedAtDesc(citizen.getId(), status);
        return reports.stream()
                .map(report -> toResponse(report, mediaService.getPublicBlurredUrl(report.getId())))
                .toList();
    }

    public List<ReportResponse> authorityList(String email, Long area, String category,
                                               Instant from, Instant to,
                                               Double nearLat, Double nearLng) {
        User authority = getUser(email);
        if (authority.getRole() != Role.AUTHORITY && authority.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Authority access required");
        }
        List<Report> reports = reportRepository.findAuthorityReports(area, category, from, to);
        if (nearLat != null && nearLng != null) {
            reports = reports.stream()
                    .filter(report -> report.getGpsLat() != null
                            && report.getGpsLng() != null
                            && GeoUtils.haversineMeters(nearLat, nearLng,
                            report.getGpsLat(), report.getGpsLng()) <= 1000.0)
                    .toList();
        }
        return reports.stream()
                .map(report -> toResponse(report, mediaService.getPublicBlurredUrl(report.getId())))
                .toList();
    }

    public Report getRequiredReport(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Report not found"));
    }

    public Report getRequiredForUser(String email, Long id) {
        Report report = getRequiredReport(id);
        User user = getUser(email);
        if (!report.getUserId().equals(user.getId())
                && user.getRole() != Role.AUTHORITY
                && user.getRole() != Role.ADMIN) {
            throw new ForbiddenException("You cannot access this report");
        }
        return report;
    }

    @Transactional
    public ReportResponse startWork(String email, Long id) {
        User authority = getUser(email);
        if (authority.getRole() != Role.AUTHORITY && authority.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only authority users may start work");
        }
        Report report = getRequiredReport(id);
        Assignment assignment = assignmentRepository.findByReportId(id)
                .orElseThrow(() -> new BadRequestException("Report is not assigned to a team"));
        validateAuthorityTeam(authority, assignment.getTeamId(), report);
        if (report.getStatus() != ReportStatus.ASSIGNED) {
            throw new BadRequestException("Only an assigned report can be started");
        }
        report.setStatus(ReportStatus.IN_PROGRESS);
        report = reportRepository.save(report);
        writeEvent(report, authority.getId(), "IN_PROGRESS", "Authority started work");
        return toResponse(report, mediaService.getPublicBlurredUrl(report.getId()));
    }

    @Transactional
    public ReportResponse resolve(String email, Long id, MultipartFile photo,
                                  double gpsLat, double gpsLng) throws java.io.IOException {
        if (photo == null || photo.isEmpty()) {
            throw new BadRequestException("An after photo is required");
        }
        GeoUtils.validateChennaiCoordinates(gpsLat, gpsLng, "After-photo GPS");
        User authority = getUser(email);
        if (authority.getRole() != Role.AUTHORITY && authority.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only authority users may resolve reports");
        }
        Report report = getRequiredReport(id);
        Assignment assignment = assignmentRepository.findByReportId(id)
                .orElseThrow(() -> new BadRequestException("Report is not assigned to a team"));
        validateAuthorityTeam(authority, assignment.getTeamId(), report);
        if (report.getStatus() != ReportStatus.IN_PROGRESS) {
            throw new BadRequestException("Report must be IN_PROGRESS before resolution");
        }
        if (GeoUtils.haversineMeters(gpsLat, gpsLng, report.getGpsLat(), report.getGpsLng()) > 150.0) {
            throw new BadRequestException("After-photo GPS must be within 150 metres of the original");
        }
        var media = mediaService.store(report.getId(), photo, MediaType.AFTER, gpsLat, gpsLng);
        report.setStatus(ReportStatus.RESOLVED);
        report.setResolvedAt(Instant.now());
        report.setVisibleOnMap(true);
        report = reportRepository.save(report);
        writeEvent(report, authority.getId(), "RESOLVED", "Authority resolved the report");
        return toResponse(report, media.getBlurredUrl());
    }

    private void validateAuthorityTeam(User authority, Long teamId, Report report) {
        if (authority.getRole() == Role.ADMIN) {
            return;
        }
        if (authority.getTeamId() == null || !authority.getTeamId().equals(teamId)) {
            throw new ForbiddenException("The authority user is not a member of the assigned team");
        }
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));
        if (team.getAreaId() == null
                || report.getAreaId() == null
                || !team.getAreaId().equals(report.getAreaId())) {
            throw new ForbiddenException("The team cannot act outside its area");
        }
    }

    private void writeEvent(Report report, Long actorId, String eventType, String note) {
        ReportEvent event = ReportEvent.builder()
                .reportId(report.getId())
                .actorId(actorId)
                .eventType(eventType)
                .note(note)
                .createdAt(Instant.now())
                .build();
        reportEventRepository.save(event);
        reportEventPublisher.publish(report, eventType);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private Area findNearestArea(double lat, double lng) {
        return areaRepository.findAll().stream()
                .filter(area -> area.getName() != null)
                .min((left, right) -> Double.compare(
                        areaDistance(lat, lng, left.getName()),
                        areaDistance(lat, lng, right.getName())))
                .orElseThrow(() -> new BadRequestException("No Chennai area is configured"));
    }

    private double areaDistance(double lat, double lng, String areaName) {
        return switch (areaName) {
            case "Perambur" -> GeoUtils.haversineMeters(lat, lng, 13.1184, 80.2436);
            case "Ambattur" -> GeoUtils.haversineMeters(lat, lng, 13.1143, 80.1548);
            case "Anna Nagar" -> GeoUtils.haversineMeters(lat, lng, 13.0850, 80.2101);
            case "T. Nagar" -> GeoUtils.haversineMeters(lat, lng, 13.0418, 80.2341);
            case "Adyar" -> GeoUtils.haversineMeters(lat, lng, 13.0067, 80.2206);
            case "Velachery" -> GeoUtils.haversineMeters(lat, lng, 12.9815, 80.2180);
            default -> Double.MAX_VALUE;
        };
    }

    private ReportResponse toResponse(Report report, String blurredUrl) {
        return new ReportResponse(
                report.getId(), report.getAreaId(), report.getCategory(), report.getDescription(),
                report.getGpsLat(), report.getGpsLng(), report.getPinLat(), report.getPinLng(),
                report.getStatus().name(), report.getPriorityLevel(), report.getPriorityScore(),
                blurredUrl, report.getCreatedAt(), report.getResolvedAt());
    }
}