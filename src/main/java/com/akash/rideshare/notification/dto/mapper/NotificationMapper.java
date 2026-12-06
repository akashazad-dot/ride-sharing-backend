package com.akash.rideshare.notification.dto.mapper;
import com.akash.rideshare.notification.dto.response.NotificationResponse;
import com.akash.rideshare.notification.entity.Notification;
import org.springframework.stereotype.Component;

@Component
public record NotificationMapper() {
    public NotificationResponse toNotificationResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .rideId(
                        notification.getRide() != null ? notification.getRide().getId() : null
                )
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .read(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
