package com.akash.rideshare.entity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByDriverId(UUID driverId);
    boolean existsByVehicleNumber(String vehicleNumber);
}
