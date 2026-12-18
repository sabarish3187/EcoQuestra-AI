package com.ecoquestra.report;

import com.ecoquestra.area.AreaRepository;
import com.ecoquestra.media.MediaService;
import com.ecoquestra.priority.PriorityService;
import com.ecoquestra.realtime.ReportEventPublisher;
import com.ecoquestra.team.AssignmentRepository;
import com.ecoquestra.team.TeamRepository;
import com.ecoquestra.user.Role;
import com.ecoquestra.user.User;
import com.ecoquestra.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReportServiceTest {

    @Test
    void rejectsPinOutsideOneHundredMetres() {
        ReportRepository reports = mock(ReportRepository.class);
        UserRepository users = mock(UserRepository.class);
        AreaRepository areas = mock(AreaRepository.class);
        MediaService media = mock(MediaService.class);
        ReportEventRepository events = mock(ReportEventRepository.class);
        ReportEventPublisher publisher = mock(ReportEventPublisher.class);
        PriorityService priority = mock(PriorityService.class);
        AssignmentRepository assignments = mock(AssignmentRepository.class);
        TeamRepository teams = mock(TeamRepository.class);

        when(users.findByEmail("citizen@example.com")).thenReturn(Optional.of(
                User.builder().id(1L).email("citizen@example.com").role(Role.CITIZEN).build()));

        ReportService service = new ReportService(reports, users, areas, media, events,
                publisher, priority, assignments, teams);

        MockMultipartFile photo = new MockMultipartFile(
                "photo", "photo.jpg", "image/jpeg", new byte[]{1, 2, 3});

        assertThrows(com.ecoquestra.common.BadRequestException.class,
                () -> service.create("citizen@example.com", photo,
                        13.0827, 80.2707, 13.0900, 80.2800,
                        "Waste", "Illegal dumping"));
    }
}
