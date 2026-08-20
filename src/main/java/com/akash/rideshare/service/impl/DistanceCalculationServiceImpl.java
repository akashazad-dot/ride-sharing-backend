package com.akash.rideshare.service.impl;

import com.akash.rideshare.entity.Location;
import com.akash.rideshare.service.DistanceCalculationService;
import org.springframework.stereotype.Service;

@Service
public class DistanceCalculationServiceImpl
        implements DistanceCalculationService {

    private static final double EARTH_RADIUS_KM = 6371.0;

    @Override
    public double calculateDistance(
            Location pickupLocation,
            Location dropLocation) {

        double pickupLatitude =
                Math.toRadians(pickupLocation.getLatitude());

        double pickupLongitude =
                Math.toRadians(pickupLocation.getLongitude());

        double dropLatitude =
                Math.toRadians(dropLocation.getLatitude());

        double dropLongitude =
                Math.toRadians(dropLocation.getLongitude());

        double latitudeDifference =
                dropLatitude - pickupLatitude;

        double longitudeDifference =
                dropLongitude - pickupLongitude;

        double haversineValue =
                Math.sin(latitudeDifference / 2)
                        * Math.sin(latitudeDifference / 2)
                        +
                        Math.cos(pickupLatitude)
                                * Math.cos(dropLatitude)
                                * Math.sin(longitudeDifference / 2)
                                * Math.sin(longitudeDifference / 2);

        double centralAngle =
                2 * Math.atan2(
                        Math.sqrt(haversineValue),
                        Math.sqrt(1 - haversineValue)
                );

        return EARTH_RADIUS_KM * centralAngle;
    }
}