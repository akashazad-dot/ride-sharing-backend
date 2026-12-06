package com.akash.rideshare.notification.service;

import com.akash.rideshare.common.exception.UserNotFoundException;
import com.akash.rideshare.entity.Ride;
import com.akash.rideshare.entity.RideRepository;
import com.akash.rideshare.notification.dto.mapper.NotificationMapper;
import com.akash.rideshare.notification.dto.response.NotificationResponse;
import com.akash.rideshare.notification.entity.Notification;
import com.akash.rideshare.notification.enums.NotificationType;
import com.akash.rideshare.notification.repository.NotificationRepository;
import com.akash.rideshare.notification.websocket.NotificationPublisher;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final RideRepository rideRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationPublisher notificationPublisher;

    @Override
    public Notification createNotification(
            Long rideId,
            NotificationType type,
            String title,
            String message,
            UUID recipientId
    ){
        User recipient = userRepository.findById(recipientId).orElseThrow(()-> new UserNotFoundException("Recipient not found."));
        Ride ride = rideRepository.findById(rideId).orElseThrow(()-> new RuntimeException("Ride not found."));
        Notification notification = new Notification();

        notification.setRecipient(recipient);
        notification.setRide(ride);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        Notification savedNotification = notificationRepository.save(notification);
        NotificationResponse response = notificationMapper.toNotificationResponse(savedNotification);
        String recipientEmail = recipient.getEmail();

        if(TransactionSynchronizationManager.isActualTransactionActive()){
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                @Override
                public void afterCommit() {
                    notificationPublisher.publishNotification(recipientEmail, response);
                }
            });
        }else{
            notificationPublisher.publishNotification(recipientEmail, response);
        }
        return savedNotification;
    }

    @Override
    public List<Notification> getMyNotifications(){
        User currentUser = getCurrentUser();

        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(currentUser.getId());
    }

    @Override
    public void markAsRead(Long notificationId){
        User currentUser = getCurrentUser();
        Notification notification = notificationRepository.findById(notificationId).orElseThrow(()-> new RuntimeException("Notification not found."));

        if(!notification.getRecipient().getId().equals(currentUser.getId())){
            throw new AccessDeniedException("You are not allowed to read this notification.");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }


    @Override
    public long getUnreadNotificationsCount() {
        User currentUser = getCurrentUser();

        return notificationRepository
                .countByRecipientIdAndReadFalse(currentUser.getId());
    }


    private User getCurrentUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(()-> new UserNotFoundException("User not found."));
    }


}
