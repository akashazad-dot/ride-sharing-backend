package com.akash.rideshare.notification.controller;

import com.akash.rideshare.common.dto.ApiResponse;
import com.akash.rideshare.notification.dto.mapper.NotificationMapper;
import com.akash.rideshare.notification.dto.response.NotificationResponse;
import com.akash.rideshare.notification.entity.Notification;
import com.akash.rideshare.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;
    private final NotificationMapper notificationMapper;
    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getMyNotifications() {

        List<Notification> notifications =
                notificationService.getMyNotifications();

        List<NotificationResponse> responseList =
                notifications.stream()
                        .map(notificationMapper::toNotificationResponse)
                        .toList();

        ApiResponse<List<NotificationResponse>> response =
                ApiResponse.<List<NotificationResponse>>builder()
                        .success(true)
                        .message("Notifications fetched successfully.")
                        .data(responseList)
                        .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable Long notificationId){
        notificationService.markAsRead(notificationId);

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Notification marked as read.")
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadNotificationsCount() {

        long count = notificationService.getUnreadNotificationsCount();

        ApiResponse<Long> response = ApiResponse.<Long>builder()
                .success(true)
                .message("Unread notification count fetched successfully.")
                .data(count)
                .build();


        return ResponseEntity.ok(response);
    }
}
