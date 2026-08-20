package com.akash.rideshare.service;

import com.akash.rideshare.entity.Location;

public interface DistanceCalculationService {

    double calculateDistance(Location pickupLocation, Location dropLocation);
}
