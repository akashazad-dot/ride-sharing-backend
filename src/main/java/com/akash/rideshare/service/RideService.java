package com.akash.rideshare.service;

import com.akash.rideshare.dto.BookSeatRequest;
import com.akash.rideshare.dto.CreateRideRequest;
import com.akash.rideshare.entity.DriverLocation;
import com.akash.rideshare.entity.Ride;
import com.akash.rideshare.entity.RideBooking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;

import java.time.LocalDate;
import java.util.List;

public interface RideService {

    Ride createRide(CreateRideRequest request);

    Page<Ride> searchRides(String from, String to, LocalDate date, Integer seats, BigDecimal maxPrice, Pageable pageable);

    RideBooking bookSeat(Long rideId, BookSeatRequest request);

    RideBooking acceptBooking(Long bookingId);

    RideBooking rejectBooking(Long bookingId);

    RideBooking cancelBooking(Long bookingId);

    Ride startRide(Long rideId);

    Ride completeRide(Long rideId);

    Ride cancelRide(Long rideId);

    List<Ride> getMyCreatedRides();

    List<RideBooking> getMyBookings();

    List<RideBooking> getRideBookings(Long rideId);

    DriverLocation getDriverLocation(Long rideId);

}