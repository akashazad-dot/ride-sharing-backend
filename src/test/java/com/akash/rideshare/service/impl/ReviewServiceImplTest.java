package com.akash.rideshare.service.impl;
import com.akash.rideshare.common.exception.InvalidRideStateException;
import com.akash.rideshare.dto.SubmitReviewRequest;
import com.akash.rideshare.entity.*;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private RideRepository rideRepository;
    @Mock private RideBookingRepository rideBookingRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private User passenger;
    private User driver;
    private Ride ride;

    @BeforeEach
    void setUp() {
        passenger = new User();
        passenger.setId(UUID.randomUUID());
        passenger.setEmail("amit@gmail.com");

        driver = new User();
        driver.setId(UUID.randomUUID());

        ride = new Ride();
        ride.setId(1L);
        ride.setDriver(driver);
        ride.setRideStatus(RideStatus.COMPLETED);

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(passenger.getEmail(), null);
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(userRepository.findByEmail(passenger.getEmail())).thenReturn(Optional.of(passenger));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void submitReview_Success() {
        SubmitReviewRequest request = new SubmitReviewRequest();
        request.setRating(5);
        request.setReview("Smooth and punctual ride.");

        when(rideRepository.findById(1L)).thenReturn(Optional.of(ride));
        when(rideBookingRepository.existsByRideIdAndPassengerIdAndBookingStatus(
                1L, passenger.getId(), BookingStatus.ACCEPTED)).thenReturn(true);
        when(reviewRepository.existsByRideIdAndPassengerId(1L, passenger.getId()))
                .thenReturn(false);
        when(reviewRepository.save(any(Review.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Review saved = reviewService.submitReview(1L, request);

        assertEquals(5, saved.getRating());
        assertEquals("Smooth and punctual ride.", saved.getReview());
        assertEquals(driver, saved.getDriver());
        assertEquals(passenger, saved.getPassenger());
    }

    @Test
    void submitReview_RideNotCompleted_ThrowsInvalidRideState() {
        ride.setRideStatus(RideStatus.SCHEDULED);
        when(rideRepository.findById(1L)).thenReturn(Optional.of(ride));
        when(rideBookingRepository.existsByRideIdAndPassengerIdAndBookingStatus(
                1L, passenger.getId(), BookingStatus.ACCEPTED)).thenReturn(true);

        assertThrows(InvalidRideStateException.class,
                () -> reviewService.submitReview(1L, new SubmitReviewRequest()));

        verify(reviewRepository, never()).save(any());
    }

    @Test
    void submitReview_DuplicateReview_ThrowsInvalidRideState() {
        when(rideRepository.findById(1L)).thenReturn(Optional.of(ride));
        when(rideBookingRepository.existsByRideIdAndPassengerIdAndBookingStatus(
                1L, passenger.getId(), BookingStatus.ACCEPTED)).thenReturn(true);
        when(reviewRepository.existsByRideIdAndPassengerId(1L, passenger.getId()))
                .thenReturn(true);

        assertThrows(InvalidRideStateException.class,
                () -> reviewService.submitReview(1L, new SubmitReviewRequest()));

        verify(reviewRepository, never()).save(any());
    }
}