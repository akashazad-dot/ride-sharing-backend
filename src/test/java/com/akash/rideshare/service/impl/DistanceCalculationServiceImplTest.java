package com.akash.rideshare.service.impl;

import com.akash.rideshare.entity.Location;
import com.akash.rideshare.service.DistanceCalculationService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DistanceCalculationServiceImplTest {

    private final DistanceCalculationService distanceCalculationService =
            new DistanceCalculationServiceImpl();

    @Test
    void shouldCalculateDistanceBetweenTwoLocations() {

        Location pickupLocation = new Location(
                "Location A",
                18.5204,
                73.8567
        );

        Location dropLocation = new Location(
                "Location B",
                18.5314,
                73.8446
        );

        double distance = distanceCalculationService.calculateDistance(
                pickupLocation,
                dropLocation
        );

        assertEquals(1.77, distance, 0.05);
    }
}