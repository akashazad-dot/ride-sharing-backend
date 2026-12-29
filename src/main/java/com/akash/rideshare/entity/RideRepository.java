package com.akash.rideshare.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {

    Optional<Ride> findByDriverIdAndRideStatusIn(
            UUID driverId,
            List<RideStatus> rideStatuses
    );

    List<Ride> findByDriverIdOrderByDepartureDateDescDepartureTimeDesc(UUID driverId);
    @Query("""
           SELECT r FROM Ride r
           WHERE r.rideStatus = com.akash.rideshare.entity.RideStatus.SCHEDULED
             AND LOWER(r.fromLocation.address) LIKE LOWER(CONCAT('%', :from, '%'))
             AND LOWER(r.toLocation.address) LIKE LOWER(CONCAT('%', :to, '%'))
             AND r.departureDate = :date
             AND r.availableSeats >= :seats
             AND (:maxPrice IS NULL OR r.pricePerSeat <= :maxPrice)
    """)
    Page<Ride> searchScheduledRides(
            @Param("from") String from,
            @Param("to") String to,
            @Param("date") LocalDate date,
            @Param("seats") Integer seats,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );

    Long countByDriverId(UUID driverId);

    Long countByDriverIdAndRideStatus(UUID driverId, RideStatus rideStatus);

    long countByRideStatus(RideStatus rideStatus);

    @Query("""
           SELECT COALESCE(SUM(b.totalPrice), 0)
           FROM RideBooking b
           WHERE b.ride.driver.id = :driverId
             AND b.bookingStatus = com.akash.rideshare.entity.BookingStatus.ACCEPTED
             AND b.ride.rideStatus = com.akash.rideshare.entity.RideStatus.COMPLETED
    """)
    BigDecimal findTotalEarningsByDriverId(@Param("driverId") UUID driverId);

    Page<Ride> findByRideStatus(RideStatus rideStatus, Pageable pageable);
}