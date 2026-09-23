package com.akash.rideshare.notification.websocket;

public interface LocationPublisher {
    void publishLocation(LocationEvent event);
}
