package com.akash.rideshare.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PhoneOtpRepository extends JpaRepository<PhoneOtp, Long> {
    Optional<PhoneOtp> findTopByUserIdAndUsedFalseOrderByCreatedAtDesc(UUID driverId);

    long countByUserIdAndCreatedAtAfter(UUID userId, LocalDateTime after);
}
