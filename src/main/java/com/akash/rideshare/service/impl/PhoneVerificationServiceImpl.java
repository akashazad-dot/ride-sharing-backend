package com.akash.rideshare.service.impl;

import com.akash.rideshare.entity.PhoneVerificationToken;
import com.akash.rideshare.entity.PhoneVerificationTokenRepository;
import com.akash.rideshare.service.PhoneVerificationService;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhoneVerificationServiceImpl implements PhoneVerificationService {
    private static final long OTP_EXPIRY_MINUTES = 5;
    private static final int MAX_OTP_PER_HOUR = 5;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final PhoneVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional

    public void sendOtp(User user){
        if(user.isPhoneVerified()){
            throw new IllegalStateException("Phone number is already verified.");
        }

        long recentCount = tokenRepository.countByUserAndCreatedAtAfter(
                user, Instant.now().minus(1, ChronoUnit.HOURS));

        if(recentCount >= MAX_OTP_PER_HOUR){
            throw new IllegalStateException("Too many OTP requests. Please try again later.");
        }

        String otp = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));

        PhoneVerificationToken token = PhoneVerificationToken.builder()
                .otp(otp)
                .user(user)
                .expiresAt(Instant.now().plus(OTP_EXPIRY_MINUTES, ChronoUnit.MINUTES))
                .used(false)
                .createdAt(Instant.now())
                .build();

        tokenRepository.save(token);

        // Dev mode: log OTP instead of calling a paid SMS provider (Twilio/MSG91)
        log.info("PHONE OTP for {} ({}): {}", user.getEmail(), user.getPhoneNumber(), otp);
    }


    @Override
    @Transactional
    public void verifyOtp(User user, String otp) {
        if (user.isPhoneVerified()) {
            throw new IllegalStateException("Phone number is already verified.");
        }

        PhoneVerificationToken latestToken = tokenRepository
                .findTopByUserAndUsedFalseOrderByCreatedAtDesc(user)
                .orElseThrow(() -> new IllegalArgumentException("No active OTP found. Please request a new one."));

        if (latestToken.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalStateException("OTP has expired. Please request a new one.");
        }

        if (!latestToken.getOtp().equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP.");
        }

        user.setPhoneVerified(true);
        userRepository.save(user);

        latestToken.setUsed(true);
        tokenRepository.save(latestToken);
    }
}
