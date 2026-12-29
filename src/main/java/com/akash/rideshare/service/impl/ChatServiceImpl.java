package com.akash.rideshare.service.impl;

import com.akash.rideshare.common.exception.InvalidRideStateException;
import com.akash.rideshare.common.exception.RideNotFoundException;
import com.akash.rideshare.common.exception.UserNotFoundException;
import com.akash.rideshare.dto.response.ChatMessageResponse;
import com.akash.rideshare.entity.*;
import com.akash.rideshare.service.ChatService;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final RideRepository rideRepository;
    private final RideBookingRepository rideBookingRepository;
    private final UserRepository userRepository;

    @Transactional
    @Override
    public ChatMessageResponse sendMessage(Long rideId,String content,String senderEmail) {
        if(content==null || content.trim().isEmpty()){
            throw new InvalidRideStateException("Message content cannot be empty");
        }

        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new InvalidRideStateException("User not found"));

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new InvalidRideStateException("Ride not found"));

        validateChatParticipant(ride,sender);

        ChatMessage message = new ChatMessage();
        message.setRide(ride);
        message.setSender(sender);
        message.setContent(content.trim());
        message.setSentAt(LocalDateTime.now());

        ChatMessage saved = chatMessageRepository.save(message);

        return toResponse(saved);

    }

    @Override
    public List<ChatMessageResponse> getChatHistory(Long rideId){
        User currentUser =  getCurrentUser();
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(()-> new RideNotFoundException("Ride not found"));

        validateChatParticipant(ride,currentUser);
        return chatMessageRepository.findByRideIdOrderBySentAtAsc(rideId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void validateChatParticipant(Ride ride, User user) {
        boolean isDriver = ride.getDriver().getId().equals(user.getId());
        boolean isAcceptedPassenger = rideBookingRepository.existsByRideIdAndPassengerIdAndBookingStatus(
                ride.getId(),
                user.getId(),
                BookingStatus.ACCEPTED
        );

        if((!isDriver && !isAcceptedPassenger)){
            throw new AccessDeniedException("Only the ride's driver and accepted passengers can access this chat.");
        }
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(()-> new UserNotFoundException("User not found"));
    }

    private ChatMessageResponse toResponse(ChatMessage message){
        return ChatMessageResponse.builder()
                .id(message.getId())
                .rideId(message.getRide().getId())
                .senderId(message.getSender().getId())
                .senderName(message.getSender().getFullName())
                .senderRole(message.getSender().getRole().name())
                .content(message.getContent())
                .sentAt(message.getSentAt())
                .build();

    }
}
