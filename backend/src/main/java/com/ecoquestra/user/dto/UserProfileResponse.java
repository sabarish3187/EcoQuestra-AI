package com.ecoquestra.user.dto;

import com.ecoquestra.user.Role;

public record UserProfileResponse(Long id, String name, String email, Role role, Long teamId) {
}
