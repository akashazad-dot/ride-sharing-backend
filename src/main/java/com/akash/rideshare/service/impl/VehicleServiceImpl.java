package com.akash.rideshare.service.impl;

import com.akash.rideshare.common.exception.InvalidRideStateException;
import com.akash.rideshare.common.exception.UserNotFoundException;
import com.akash.rideshare.dto.CreateVehicleRequest;
import com.akash.rideshare.entity.Vehicle;
import com.akash.rideshare.entity.VehicleRepository;
import com.akash.rideshare.entity.VerificationStatus;
import com.akash.rideshare.service.VehicleService;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    @Override
    public Vehicle createVehicle(CreateVehicleRequest request) {
        User driver = getCurrentUser();

        vehicleRepository.findByDriverId(driver.getId())
                .ifPresent(vehicle -> {
                    throw new InvalidRideStateException("Driver already has a registered vehicle.");
                });

        if (vehicleRepository.existsByVehicleNumber(request.getVehicleNumber())) {
            throw new InvalidRideStateException("Vehicle number already exists.");
        }

        if (vehicleRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new InvalidRideStateException("Driving license number already exists.");
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setDriver(driver);
        vehicle.setVehicleNumber(request.getVehicleNumber());
        vehicle.setVehicleModel(request.getVehicleModel());
        vehicle.setVehicleColor(request.getVehicleColor());
        vehicle.setTotalSeats(request.getTotalSeats());
        vehicle.setLicenseNumber(request.getLicenseNumber());
        vehicle.setLicenseDocumentUrl(request.getLicenseDocumentUrl());
        vehicle.setVerificationStatus(VerificationStatus.PENDING);
        vehicle.setActive(true);

        return vehicleRepository.save(vehicle);
    }

    @Override
    public Vehicle getMyVehicle() {
        User driver = getCurrentUser();

        return vehicleRepository.findByDriverId(driver.getId())
                .orElseThrow(() -> new InvalidRideStateException("Vehicle not found"));
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}