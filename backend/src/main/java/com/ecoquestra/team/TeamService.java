package com.ecoquestra.team;

import com.ecoquestra.common.NotFoundException;
import com.ecoquestra.team.dto.TeamResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {
    private final TeamRepository teamRepository;

    public List<TeamResponse> getTeams() {
        return teamRepository.findAll().stream()
                .map(team -> new TeamResponse(team.getId(), team.getName(), team.getAreaId()))
                .toList();
    }

    public Team getRequiredTeam(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Team not found"));
    }
}
