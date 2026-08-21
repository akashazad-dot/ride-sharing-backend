package com.akash.rideshare.service;

import com.akash.rideshare.dto.CreateVehicleRequest;
import com.akash.rideshare.entity.Vehicle;

public interface VehicleService {
    Vehicle createVehicle(CreateVehicleRequest request);

    Vehicle getMyVehicle();
}
