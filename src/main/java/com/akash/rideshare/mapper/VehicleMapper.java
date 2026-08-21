package com.akash.rideshare.mapper;

import com.akash.rideshare.dto.response.VehicleResponse;
import com.akash.rideshare.entity.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapper {
    public VehicleResponse toVehicleVehicle(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getVehicleNumber(),
                vehicle.getVehicleModel(),
                vehicle.getVehicleColor(),
                vehicle.isActive()
        );
    }
}
