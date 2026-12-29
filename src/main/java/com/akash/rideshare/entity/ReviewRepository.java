package com.akash.rideshare.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByRideIdAndPassengerId(Long rideId, UUID passengerId);

    @Query("""
           SELECT AVG(r.rating)
           FROM Review r
           WHERE r.driver.id = :driverId
    """)
    Double findAverageRatingByDriverId(@Param("driverId") UUID driverId);

    Long countByDriver_Id(UUID driverId);

    List<Review> findByDriver_IdOrderByCreatedAtDesc(UUID driverId);
}