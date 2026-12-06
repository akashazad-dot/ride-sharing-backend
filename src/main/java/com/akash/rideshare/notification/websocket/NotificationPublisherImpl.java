package com.akash.rideshare.notification.websocket;

import com.akash.rideshare.notification.dto.response.NotificationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationPublisherImpl implements NotificationPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void publishNotification(
            String recipientEmail,
            NotificationResponse notification) {

        log.info("Publishing notification to user: {}", recipientEmail);
        log.info("Notification ID: {}", notification.getId());

        messagingTemplate.convertAndSendToUser(
                recipientEmail,
                "/queue/notifications",
                notification
        );

        log.info("Notification sent to user destination.");
    }
}
