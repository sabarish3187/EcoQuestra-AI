package com.ecoquestra.auth;

import com.ecoquestra.auth.dto.AuthResponse;
import com.ecoquestra.auth.dto.LoginRequest;
import com.ecoquestra.auth.dto.RegisterRequest;
import com.ecoquestra.common.BadRequestException;
import com.ecoquestra.common.ForbiddenException;
import com.ecoquestra.user.Role;
import com.ecoquestra.user.User;
import com.ecoquestra.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email is already registered");
        }
        Role role = request.role() == null ? Role.CITIZEN : request.role();
        if (role != Role.CITIZEN) {
            throw new ForbiddenException("Only citizens may self-register");
        }

        User user = User.builder()
                .name(request.name().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(role)
                .createdAt(Instant.now())
                .build();
        user = userRepository.save(user);
        return response(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid email or password");
        }
        return response(user);
    }

    private AuthResponse response(User user) {
        return new AuthResponse(jwtService.generateToken(user), user.getId(),
                user.getName(), user.getEmail(), user.getRole());
    }
}
