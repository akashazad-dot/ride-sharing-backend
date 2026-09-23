package com.akash.rideshare.notification.websocket;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class LocationEvent {
    private Long rideId;

    private double latitude;

    private double longitude;

    private LocalDateTime updatedAt;
}
