package com.akash.rideshare.entity;

import com.akash.rideshare.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PhoneVerificationTokenRepository extends JpaRepository<PhoneVerificationToken, UUID> {

    Optional<PhoneVerificationToken> findTopByUserAndUsedFalseOrderByCreatedAtDesc(User user);

    long countByUserAndCreatedAtAfter(User user, Instant since);
}
