package com.akash.rideshare.notification.websocket;

import com.akash.rideshare.notification.dto.response.NotificationResponse;

public interface NotificationPublisher {
    void publishNotification(String recipientEmail,NotificationResponse notification);
}
