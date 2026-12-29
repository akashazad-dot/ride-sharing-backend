package com.akash.rideshare.service.impl;

import com.akash.rideshare.common.exception.InvalidRideStateException;
import com.akash.rideshare.entity.PasswordResetToken;
import com.akash.rideshare.entity.PasswordResetTokenRepository;
import com.akash.rideshare.service.EmailService;
import com.akash.rideshare.service.PasswordResetService;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final int RESET_CODE_EXPIRY_MINUTES = 10;
    private static final int RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_REQUESTS_PER_HOUR = 3;

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    @Override
    public void sendResetCode(String email) {
        User user = userRepository.findByEmail(email).orElse(null);

        // Return silently so we don't leak whether an email is registered
        if (user == null) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // Rate limit 1: 60-second cooldown
        tokenRepository.findTopByUserIdAndUsedFalseOrderByCreatedAtDesc(user.getId())
                .ifPresent(latest -> {
                    if (latest.getCreatedAt().plusSeconds(RESEND_COOLDOWN_SECONDS).isAfter(now)) {
                        throw new InvalidRideStateException("Please wait 60 seconds before requesting a new reset code.");
                    }
                });

        // Rate limit 2: Max 3 requests per hour
        long recentCount = tokenRepository.countByUserIdAndCreatedAtAfter(user.getId(), now.minusHours(1));
        if (recentCount >= MAX_REQUESTS_PER_HOUR) {
            throw new InvalidRideStateException("Too many reset requests. Please try again after an hour.");
        }

        String code = String.format("%06d", secureRandom.nextInt(1_000_000));

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(user)
                .resetCode(code)
                .createdAt(now)
                .expiresAt(now.plusMinutes(RESET_CODE_EXPIRY_MINUTES))
                .used(false)
                .build();

        tokenRepository.save(resetToken);

        emailService.sendPasswordResetEmail(user.getEmail(), code, RESET_CODE_EXPIRY_MINUTES);
    }

    @Transactional
    @Override
    public void resetPassword(String email, String resetCode, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidRideStateException("Invalid email or reset code."));

        PasswordResetToken latestToken = tokenRepository
                .findTopByUserIdAndUsedFalseOrderByCreatedAtDesc(user.getId())
                .orElseThrow(() -> new InvalidRideStateException("No active reset code found. Please request a new one."));

        if (latestToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidRideStateException("Reset code has expired. Please request a new one.");
        }

        if (!latestToken.getResetCode().equals(resetCode)) {
            throw new InvalidRideStateException("Invalid email or reset code.");
        }

        latestToken.setUsed(true);
        tokenRepository.save(latestToken);

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}