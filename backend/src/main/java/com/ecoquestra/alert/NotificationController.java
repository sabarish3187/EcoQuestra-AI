package com.ecoquestra.alert;

import com.ecoquestra.common.NotFoundException;
import com.ecoquestra.user.User;
import com.ecoquestra.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    @GetMapping
    public List<Notification> getNotifications(@AuthenticationPrincipal String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getTeamId() != null) {
            return notificationRepository.findByTeamIdOrderByCreatedAtDesc(user.getTeamId());
        }
        return notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(user.getId());
    }
}
