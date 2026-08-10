package com.akash.rideshare.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {
    Optional<Ride> findByPassengerIdAndRideStatusIn(
            UUID passengerId,
            List<RideStatus> rideStatuses
    );

    Optional<Ride> findByDriverIdAndRideStatusIn(
            UUID driverId,
            List<RideStatus> rideStatuses
    );

    List<Ride> findByRideStatus(RideStatus rideStatus);

    List<Ride> findByPassengerId(UUID passengerId);

    List<Ride> findByDriverId(UUID driverId);

    Long countByDriverId(UUID driverId);

    Long countByDriverIdAndRideStatus(UUID driverId,RideStatus rideStatus);

    @Query("""
           SELECT COALESCE(SUM(r.fare),0)
           FROM Ride r WHERE r.driver.id = :driverId
           AND r.rideStatus = com.akash.rideshare.entity.RideStatus.COMPLETED
    """)

    BigDecimal findTotalEarningsByDriverId(UUID driverId);
}

