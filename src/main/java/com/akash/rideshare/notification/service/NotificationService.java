package com.akash.rideshare.notification.service;

import com.akash.rideshare.notification.entity.Notification;
import com.akash.rideshare.notification.enums.NotificationType;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    Notification createNotification(
            Long rideId,
            NotificationType type,
            String title,
            String message,
            UUID recipientId
    );

    List<Notification> getMyNotifications();

    void markAsRead(Long notificationId);

    long getUnreadNotificationsCount();

}
