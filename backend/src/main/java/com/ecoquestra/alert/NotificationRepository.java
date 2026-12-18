package com.ecoquestra.alert;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByTeamIdOrderByCreatedAtDesc(Long teamId);
    List<Notification> findByRecipientUserIdOrderByCreatedAtDesc(Long userId);
}
