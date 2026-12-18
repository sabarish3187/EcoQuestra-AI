package com.ecoquestra.team;

import com.ecoquestra.team.dto.TeamResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import com.ecoquestra.alert.AlertService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {
    private final TeamService teamService;
    private final AlertService alertService;

    @GetMapping
    public List<TeamResponse> getTeams() {
        return teamService.getTeams();
    }

    @PostMapping("/{id}/assign")
    public void assign(@AuthenticationPrincipal String email,
                       @PathVariable Long id,
                       @RequestParam("reportId") Long reportId) {
        alertService.manualAssign(email, reportId, id);
    }
}
