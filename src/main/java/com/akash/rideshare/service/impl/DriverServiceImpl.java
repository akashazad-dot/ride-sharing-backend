package com.akash.rideshare.service.impl;

import com.akash.rideshare.common.exception.InvalidRideStateException;
import com.akash.rideshare.common.exception.UserNotFoundException;
import com.akash.rideshare.dto.response.DriverDashboardResponse;
import com.akash.rideshare.dto.response.DriverRatingResponse;
import com.akash.rideshare.dto.response.ReviewResponse;
import com.akash.rideshare.entity.*;
import com.akash.rideshare.mapper.ReviewMapper;
import com.akash.rideshare.service.DriverService;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.enums.Role;
import com.akash.rideshare.user.repository.UserRepository;
import com.akash.rideshare.entity.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

        private final UserRepository userRepository;
        private final ReviewRepository reviewRepository;
        private final ReviewMapper reviewMapper;
        private final RideRepository rideRepository;
        private final VehicleRepository vehicleRepository;

        @Override
        public DriverRatingResponse getDriverRatingByDriverId(UUID driverId) {

            User driver = userRepository.findById(driverId)
                    .orElseThrow(() ->
                            new UserNotFoundException("Driver not found."));

            if (driver.getRole() != Role.DRIVER) {
                throw new InvalidRideStateException("User is not a driver.");
            }

            Double averageRating = reviewRepository.findAverageRatingByDriverId(driverId);

            if(averageRating == null) {
                averageRating = 0.0;
            }

            Long totalReviews = reviewRepository.countByDriver_Id(driverId);

            return DriverRatingResponse.builder()
                    .driverId(driver.getId())
                    .driverName(driver.getFullName())
                    .averageRating(averageRating)
                    .totalReviews(totalReviews)
                    .build();
        }

        @Override
        public List<ReviewResponse> getDriverReviews(UUID driverId){
            User driver = userRepository.findById(driverId).
                    orElseThrow(() -> new UserNotFoundException("Driver not found."));

            if (driver.getRole() != Role.DRIVER) {
                throw new InvalidRideStateException("User is not a driver.");
            }

            List<Review> reviews = reviewRepository.findByDriver_IdOrderByCreatedAtDesc(driverId);
            return reviews.stream()
                    .map(reviewMapper::toReviewResponse)
                    .toList();

        }

        @Override
        public DriverDashboardResponse getDriverDashboard(UUID driverId){

            User currentUser = getCurrentUser();

            if(!currentUser.getId().equals(driverId)){
                throw new AccessDeniedException("You are not allowed to access this dashboard.");
            }

            User driver = userRepository.findById(driverId)
                    .orElseThrow(() -> new UserNotFoundException("Driver not found."));

            if(driver.getRole()!=Role.DRIVER){
                throw new InvalidRideStateException("User is not a driver.");
            }

            Long totalRides = rideRepository.countByDriverId(driverId);

            Long completedRides = rideRepository.countByDriverIdAndRideStatus(driverId, RideStatus.COMPLETED);

            Long cancelledRides = rideRepository.countByDriverIdAndRideStatus(driverId,RideStatus.CANCELLED);

            Double averageRating = reviewRepository.findAverageRatingByDriverId(driverId);

            if(averageRating == null){
                averageRating = 0.0;
            }

            Long totalReviews = reviewRepository.countByDriver_Id(driverId);

            BigDecimal totalEarning = rideRepository.findTotalEarningsByDriverId(driverId);

            return DriverDashboardResponse.builder()
                    .driverId(driver.getId())
                    .driverName(driver.getFullName())
                    .totalRides(totalRides)
                    .completedRides(completedRides)
                    .cancelledRides(cancelledRides)
                    .averageRatings(averageRating)
                    .totalReview(totalReviews)
                    .totalEarnings(totalEarning)
                    .build();
        }


        @Override
        public void goOnline(){
           User driver = getCurrentUser();

           if(driver.getRole() != Role.DRIVER){
               throw new AccessDeniedException("Only driver can go for online.");
           }

           if(driver.isOnline()){
               throw new InvalidRideStateException("Driver is already online.");
           }

           vehicleRepository.findByDriverId(driver.getId())
                           .orElseThrow(()-> new InvalidRideStateException("Driver must register a vehicle before going online."));

           driver.setOnline(true);
           userRepository.save(driver);
        }

        @Override
        public void goOffline(){
            User driver = getCurrentUser();

            if(driver.getRole() != Role.DRIVER){
                throw new AccessDeniedException("Only driver can go for offline.");
            }

            if(!driver.isOnline()){
                throw new InvalidRideStateException("Driver is already offline.");
            }

            driver.setOnline(false);
            userRepository.save(driver);
        }

        public User getCurrentUser(){
            Authentication authentication = SecurityContextHolder
                    .getContext()
                    .getAuthentication();

            String email = authentication.getName();

            return userRepository.findByEmail(email)
                    .orElseThrow(() -> new UserNotFoundException("User not found."));
        }
}
