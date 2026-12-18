package com.ecoquestra.auth.dto;

import com.ecoquestra.user.Role;

public record AuthResponse(String accessToken, Long userId, String name, String email, Role role) {
}
