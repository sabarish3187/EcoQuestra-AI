package com.ecoquestra.alert;

import com.ecoquestra.common.ForbiddenException;
import com.ecoquestra.common.NotFoundException;
import com.ecoquestra.priority.PriorityLevel;
import com.ecoquestra.report.Report;
import com.ecoquestra.report.ReportEvent;
import com.ecoquestra.report.ReportEventRepository;
import com.ecoquestra.report.ReportRepository;
import com.ecoquestra.report.ReportStatus;
import com.ecoquestra.realtime.ReportEventPublisher;
import com.ecoquestra.team.Assignment;
import com.ecoquestra.team.AssignmentRepository;
import com.ecoquestra.team.Team;
import com.ecoquestra.team.TeamRepository;
import com.ecoquestra.user.Role;
import com.ecoquestra.user.User;
import com.ecoquestra.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertService {
    private final ReportRepository reportRepository;
    private final AssignmentRepository assignmentRepository;
    private final TeamRepository teamRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final ReportEventRepository reportEventRepository;
    private final ReportEventPublisher reportEventPublisher;

    @Scheduled(fixedDelay = 300000)
    @Transactional
    public void assignCriticalReportsAutomatically() {
        for (Report report : reportRepository.findByStatus(ReportStatus.REPORTED)) {
            if (!PriorityLevel.CRITICAL.name().equals(report.getPriorityLevel())) {
                continue;
            }
            if (assignmentRepository.findByReportId(report.getId()).isPresent()) {
                continue;
            }
            if (report.getAreaId() == null) {
                continue;
            }
            teamRepository.findAll().stream()
                    .filter(team -> report.getAreaId().equals(team.getAreaId()))
                    .findFirst()
                    .ifPresent(team -> assign(report, team, null, AlertSource.AI_AUTO));
        }
    }

    @Transactional
    public void manualAssign(String email, Long reportId, Long teamId) {
        User authority = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (authority.getRole() != Role.AUTHORITY && authority.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only authority users may assign reports");
        }
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new NotFoundException("Report not found"));
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));
        if (authority.getRole() != Role.ADMIN
                && (authority.getTeamId() == null || !authority.getTeamId().equals(teamId))) {
            throw new ForbiddenException("Only your assigned team can receive this report");
        }
        if (team.getAreaId() == null || !team.getAreaId().equals(report.getAreaId())) {
            throw new ForbiddenException("Team does not cover the report area");
        }
        assignmentRepository.findByReportId(reportId).ifPresent(assignmentRepository::delete);
        assign(report, team, authority.getId(), AlertSource.MANUAL);
    }

    private void assign(Report report, Team team, Long assignedBy, AlertSource source) {
        Assignment assignment = Assignment.builder()
                .reportId(report.getId())
                .teamId(team.getId())
                .assignedBy(assignedBy)
                .alertSource(source)
                .assignedAt(Instant.now())
                .build();
        assignmentRepository.save(assignment);
        report.setStatus(ReportStatus.ASSIGNED);
        reportRepository.save(report);

        reportEventRepository.save(ReportEvent.builder()
                .reportId(report.getId())
                .actorId(assignedBy)
                .eventType("ASSIGNED")
                .note("Assigned via " + source)
                .createdAt(Instant.now())
                .build());
        notificationRepository.save(Notification.builder()
                .teamId(team.getId())
                .reportId(report.getId())
                .message("Report #" + report.getId() + " assigned to " + team.getName())
                .read(false)
                .createdAt(Instant.now())
                .build());
        reportEventPublisher.publish(report, "ASSIGNED");
    }
}
