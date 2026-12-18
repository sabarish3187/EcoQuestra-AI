package com.ecoquestra.user;

import com.ecoquestra.common.NotFoundException;
import com.ecoquestra.user.dto.LeaderboardEntry;
import com.ecoquestra.user.dto.UserProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;

    public UserProfileResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return new UserProfileResponse(user.getId(), user.getName(), user.getEmail(),
                user.getRole(), user.getTeamId());
    }

    public List<LeaderboardEntry> getLeaderboard() {
        return jdbcTemplate.query(
                """
                SELECT u.id, u.name, COUNT(r.id) AS resolved_reports
                FROM users u
                LEFT JOIN reports r ON r.user_id = u.id AND r.status = 'RESOLVED'
                WHERE u.role = 'CITIZEN'
                GROUP BY u.id, u.name
                ORDER BY resolved_reports DESC, u.name ASC
                """,
                (rs, rowNum) -> new LeaderboardEntry(
                        rs.getLong("id"), rs.getString("name"), rs.getLong("resolved_reports")));
    }
}
