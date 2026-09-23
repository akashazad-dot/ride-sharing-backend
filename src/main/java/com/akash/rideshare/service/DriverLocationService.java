package com.akash.rideshare.service;

import com.akash.rideshare.entity.DriverLocation;

public interface DriverLocationService {

    DriverLocation updateLocation(double latitude, double longitude);
    DriverLocation getCurrentLocation();

}
