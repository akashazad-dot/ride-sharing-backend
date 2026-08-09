package com.akash.rideshare.service.impl;

import com.akash.rideshare.common.exception.InvalidRideStateException;
import com.akash.rideshare.common.exception.UserNotFoundException;
import com.akash.rideshare.dto.response.DriverRatingResponse;
import com.akash.rideshare.dto.response.ReviewResponse;
import com.akash.rideshare.entity.Review;
import com.akash.rideshare.entity.ReviewRepository;
import com.akash.rideshare.mapper.ReviewMapper;
import com.akash.rideshare.service.DriverService;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.enums.Role;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

        private final UserRepository userRepository;
        private final ReviewRepository reviewRepository;
        private final ReviewMapper reviewMapper;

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
}
