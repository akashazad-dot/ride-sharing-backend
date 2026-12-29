package com.akash.rideshare.service.impl;


import com.akash.rideshare.common.exception.InvalidRideStateException;
import com.akash.rideshare.dto.BookSeatRequest;
import com.akash.rideshare.dto.CreateRideRequest;
import com.akash.rideshare.entity.*;
import com.akash.rideshare.notification.service.NotificationService;
import com.akash.rideshare.service.DistanceCalculationService;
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

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RideServiceImplTest {
    @Mock
    private RideRepository rideRepository;
    @Mock
    private RideBookingRepository rideBookingRepository;
    @Mock
    private VehicleRepository vehicleRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private DriverLocationRepository driverLocationRepository;
    @Mock
    private NotificationService notificationService;
    @Mock
    private DistanceCalculationService distanceCalculationService;


    @InjectMocks
    private RideServiceImpl rideService;

    private User driver;
    private User passenger;
    private Ride ride;

    @BeforeEach
    void setUp() {
        driver = new User();
        driver.setId(UUID.randomUUID());
        driver.setEmail("mukeshdrivertesting@gmail.com");
        driver.setFullName("Mukesh Sharma");
        driver.setPhoneVerified(true);

        passenger = new User();
        passenger.setId(UUID.randomUUID());
        passenger.setEmail("amit@gmail.com");
        passenger.setFullName("Amit Verma");
        passenger.setPhoneVerified(true);

        ride = new Ride();
        ride.setId(2L);
        ride.setDriver(driver);
        ride.setAvailableSeats(3);
        ride.setPricePerSeat(BigDecimal.valueOf(300));
        ride.setRideStatus(RideStatus.SCHEDULED);

    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockAuthUser(User user) {
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(user.getEmail(), null);
        SecurityContextHolder.getContext().setAuthentication(token);
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
    }

    @Test
    void createRide_UnverifiedDriver_ThrowsIllegalState(){
        driver.setPhoneVerified(false);
        mockAuthUser(driver);

        assertThrows(IllegalStateException.class,
                () -> rideService.createRide(new CreateRideRequest()));

        verify(rideRepository, never()).save(any());
    }

    @Test
    void bookSeat_UnverifiedPassenger_ThrowsIllegalState(){
        passenger.setPhoneVerified(false);
        mockAuthUser(passenger);

        BookSeatRequest request = new BookSeatRequest();
        request.setSeatsBooked(1);

        assertThrows(IllegalStateException.class,
                () -> rideService.bookSeat(2L, request));

        verify(rideBookingRepository, never()).save(any());
    }

    @Test
    void bookSeat_Success_CalculatesTotalPriceAndSetsPending(){
        mockAuthUser(passenger);
        when(rideRepository.findById(2L)).thenReturn(Optional.of(ride));
        when(rideBookingRepository.findByRideIdAndPassengerId(2L, passenger.getId()))
                .thenReturn(Optional.empty());
        when(rideBookingRepository.save(any(RideBooking.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        BookSeatRequest request = new BookSeatRequest();
        request.setSeatsBooked(2);

        RideBooking result = rideService.bookSeat(2L, request);

        assertEquals(BookingStatus.PENDING, result.getBookingStatus());
        assertEquals(BigDecimal.valueOf(600), result.getTotalPrice());
        verify(notificationService).createNotification(eq(2L), any(), any(), any(), eq(driver.getId()));
    }

    @Test
    void bookSeat_NotEnoughSeats_ThrowsInvalidRideState() {
        mockAuthUser(passenger);
        ride.setAvailableSeats(1);
        when(rideRepository.findById(2L)).thenReturn(Optional.of(ride));

        BookSeatRequest request = new BookSeatRequest();
        request.setSeatsBooked(2);

        assertThrows(InvalidRideStateException.class,
                () -> rideService.bookSeat(2L, request));

        verify(rideBookingRepository, never()).save(any());
    }

    @Test
    void acceptBooking_Success_DecrementsAvailableSeats() {
        mockAuthUser(driver);

        RideBooking booking = new RideBooking();
        booking.setId(10L);
        booking.setRide(ride);
        booking.setPassenger(passenger);
        booking.setSeatsBooked(2);
        booking.setBookingStatus(BookingStatus.PENDING);

        when(rideBookingRepository.findById(10L)).thenReturn(Optional.of(booking));
        when(rideBookingRepository.save(any(RideBooking.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        RideBooking accepted = rideService.acceptBooking(10L);

        assertEquals(BookingStatus.ACCEPTED, accepted.getBookingStatus());
        assertEquals(1, ride.getAvailableSeats());
        verify(rideRepository).save(ride);
    }
}
