package com.ecoquestra.realtime;

import com.ecoquestra.report.Report;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReportEventPublisher {
    private final SimpMessagingTemplate messagingTemplate;

    public void publish(Report report, String eventType) {
        messagingTemplate.convertAndSend("/topic/reports",
                java.util.Map.of("reportId", report.getId(),
                        "status", report.getStatus().name(),
                        "eventType", eventType));
    }

    public void publishNotification(String email, Object notification) {
        messagingTemplate.convertAndSendToUser(email, "/queue/notifications", notification);
    }
}
