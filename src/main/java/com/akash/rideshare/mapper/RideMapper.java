package com.akash.rideshare.mapper;

import com.akash.rideshare.dto.response.RideBookingResponse;
import com.akash.rideshare.dto.response.RideResponse;
import com.akash.rideshare.entity.Ride;
import com.akash.rideshare.entity.RideBooking;
import org.springframework.stereotype.Component;

@Component
public class RideMapper {

    public RideResponse toRideResponse(Ride ride) {
        return RideResponse.builder()
                .rideId(ride.getId())
                .driverId(ride.getDriver().getId())
                .driverName(ride.getDriver().getFullName())
                .fromAddress(ride.getFromLocation().getAddress())
                .toAddress(ride.getToLocation().getAddress())
                .distanceKm(ride.getDistanceKm())
                .departureDate(ride.getDepartureDate())
                .departureTime(ride.getDepartureTime())
                .totalSeats(ride.getTotalSeats())
                .availableSeats(ride.getAvailableSeats())
                .pricePerSeat(ride.getPricePerSeat())
                .rideStatus(ride.getRideStatus())
                .createdAt(ride.getCreatedAt())
                .build();
    }

    public RideBookingResponse toBookingResponse(RideBooking booking) {
        Ride ride = booking.getRide();
        return RideBookingResponse.builder()
                .bookingId(booking.getId())
                .rideId(ride.getId())
                .passengerId(booking.getPassenger().getId())
                .passengerName(booking.getPassenger().getFullName())
                .driverId(ride.getDriver().getId())
                .driverName(ride.getDriver().getFullName())
                .fromAddress(ride.getFromLocation().getAddress())
                .toAddress(ride.getToLocation().getAddress())
                .departureDate(ride.getDepartureDate())
                .departureTime(ride.getDepartureTime())
                .seatsBooked(booking.getSeatsBooked())
                .totalPrice(booking.getTotalPrice())
                .bookingStatus(booking.getBookingStatus())
                .paymentStatus(booking.getPaymentStatus())
                .bookedAt(booking.getBookedAt())
                .build();
    }
}