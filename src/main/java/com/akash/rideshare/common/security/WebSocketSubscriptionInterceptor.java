package com.akash.rideshare.common.security;

import com.akash.rideshare.entity.BookingStatus;
import com.akash.rideshare.entity.Ride;
import com.akash.rideshare.entity.RideBookingRepository;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import com.akash.rideshare.entity.RideRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class WebSocketSubscriptionInterceptor implements ChannelInterceptor {

    private final RideBookingRepository rideBookingRepository;
    private final UserRepository userRepository;
    private final RideRepository rideRepository;

    private static final Pattern LOCATION_DESTINATION =
            Pattern.compile("/topic/ride/(\\d+)/location");

    private static final Pattern CHAT_DESTINATION =
            Pattern.compile("/topic/ride/(\\d+)/chat");

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            String destination = accessor.getDestination();

            if (destination == null) {
                return message;
            }

            Authentication authentication = (Authentication) accessor.getUser();
            if (authentication == null || !authentication.isAuthenticated()) {
                throw new AccessDeniedException("Authentication required");
            }

            Matcher matcher = LOCATION_DESTINATION.matcher(destination);

            if (matcher.matches()) {
                Long rideId = Long.valueOf(matcher.group(1));

                User passenger = userRepository.findByEmail(authentication.getName())
                        .orElseThrow(() -> new AccessDeniedException("User not found."));

                boolean allowed = rideBookingRepository.existsByRideIdAndPassengerIdAndBookingStatus(
                        rideId,
                        passenger.getId(),
                        BookingStatus.ACCEPTED
                );

                if (!allowed) {
                    throw new AccessDeniedException("You are not allowed to subscribe to this ride.");
                }
            }

            Matcher chatMatcher = CHAT_DESTINATION.matcher(destination);
            if(chatMatcher.matches()) {
                Long rideId = Long.valueOf(chatMatcher.group(1));

                User user = userRepository.findByEmail(authentication.getName())
                        .orElseThrow(() -> new AccessDeniedException("User not found."));

                Ride ride = rideRepository.findById(rideId)
                        .orElseThrow(() -> new AccessDeniedException("Ride not found."));

                boolean isDriver = ride.getDriver().getId().equals(user.getId());
                boolean isAccepted = rideBookingRepository.existsByRideIdAndPassengerIdAndBookingStatus(rideId,user.getId(), BookingStatus.ACCEPTED);
                if(!isDriver && !isAccepted) {
                    throw new AccessDeniedException("You are not allowed to subscribe to this ride chat.");
                }
            }
        }

        return message;
    }
}