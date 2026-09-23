package com.akash.rideshare.service.impl;

import com.akash.rideshare.common.exception.UserNotFoundException;
import com.akash.rideshare.entity.*;
import com.akash.rideshare.notification.websocket.LocationEvent;
import com.akash.rideshare.notification.websocket.LocationPublisher;
import com.akash.rideshare.service.DriverLocationService;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DriverLocationServiceImpl implements DriverLocationService {
    private final DriverLocationRepository driverLocationRepository;
    private final UserRepository userRepository;
    private final RideRepository rideRepository;
    private final LocationPublisher locationPublisher;


    @Override
    public DriverLocation updateLocation(double latitude, double longitude) {
        User driver = getCurrentUser();

        if(!driver.getRole().name().equals("DRIVER")){
            throw new AccessDeniedException("Only driver can update location");
        }

        DriverLocation driverLocation = driverLocationRepository.findByDriverId(driver.getId())
                .orElseGet(DriverLocation::new);

        driverLocation.setDriver(driver);
        driverLocation.setLatitude(latitude);
        driverLocation.setLongitude(longitude);
        driverLocation.setUpdatedAt(LocalDateTime.now());

        DriverLocation savedLocation = driverLocationRepository.save(driverLocation);

        rideRepository.findByDriverIdAndRideStatusIn(
                driver.getId(),
                java.util.List.of(
                        RideStatus.ACCEPTED,
                        RideStatus.ARRIVED,
                        RideStatus.STARTED
                )
        ).ifPresent(ride -> {
            LocationEvent event = new LocationEvent(
                    ride.getId(),
                    savedLocation.getLatitude(),
                    savedLocation.getLongitude(),
                    savedLocation.getUpdatedAt()
            );
            locationPublisher.publishLocation(event);
        });

        return savedLocation;
    }

    @Override
    public DriverLocation getCurrentLocation() {
        User driver = getCurrentUser();
        if(!driver.getRole().name().equals("DRIVER")){
            throw new AccessDeniedException("Only driver can access location");
        }

        return  driverLocationRepository.findByDriverId(driver.getId())
                .orElseThrow(()-> new UserNotFoundException("Driver location not found"));
    }

    public User getCurrentUser() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            String email = authentication.getName();
            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new UserNotFoundException("User not found"));
    }
}
