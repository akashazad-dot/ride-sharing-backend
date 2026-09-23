package com.akash.rideshare.notification.websocket;

import lombok.AllArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class LocationPublisherImpl implements LocationPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void publishLocation(LocationEvent event) {

        String destination = "/topic/ride/"
                + event.getRideId()
                + "/location";

        messagingTemplate.convertAndSend(destination, event);
    }
}