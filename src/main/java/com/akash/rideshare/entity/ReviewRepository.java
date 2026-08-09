package com.akash.rideshare.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByRideId(Long rideId);

    @Query(""" 
           Select AVG(r.rating)
           FROM Review r
           where r.driver.id= :driverId""")

    Double findAverageRatingByDriverId(UUID driverId);

    Long countByDriver_Id(UUID driverId);

    List<Review> findByDriver_IdOrderByCreatedAtDesc(UUID driverId);

}
