package com.akash.rideshare.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RideBookingRepository extends JpaRepository<RideBooking, Long> {

    Optional<RideBooking> findByRideIdAndPassengerId(Long rideId, UUID passengerId);

    boolean existsByRideIdAndPassengerIdAndBookingStatus(Long rideId,UUID passengerId,BookingStatus bookingStatus);

    List<RideBooking> findByRideIdOrderByBookedAtDesc(Long rideId);

    List<RideBooking> findByRideIdAndBookingStatusIn(
            Long rideId,
            List<BookingStatus> statuses
    );

    List<RideBooking> findByPassengerIdOrderByBookedAtDesc(UUID passengerId);
}
