package com.akash.rideshare.mapper;

import com.akash.rideshare.dto.response.DriverLocationResponse;
import com.akash.rideshare.entity.DriverLocation;
import org.springframework.stereotype.Component;

@Component
public class DriverLocationMapper {
    public DriverLocationResponse  toDriverLocationResponse(DriverLocation driverLocation) {
        return new DriverLocationResponse(
                driverLocation.getLatitude(),
                driverLocation.getLongitude(),
                driverLocation.getUpdatedAt()
        );
    }
}
