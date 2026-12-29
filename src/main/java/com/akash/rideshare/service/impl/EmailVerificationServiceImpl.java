package com.akash.rideshare.service.impl;

import com.akash.rideshare.entity.EmailVerificationToken;
import com.akash.rideshare.entity.EmailVerificationTokenRepository;
import com.akash.rideshare.service.EmailService;
import com.akash.rideshare.service.EmailVerificationService;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailVerificationServiceImpl implements EmailVerificationService {
    private static final long TOKEN_EXPIRY_HOURS = 24;

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public void createAndSendVerificationToken(User user){
        String tokenValue = UUID.randomUUID().toString();
        EmailVerificationToken verificationToken = EmailVerificationToken.builder()
                .token(tokenValue)
                .user(user)
                .expiresAt(Instant.now().plus(TOKEN_EXPIRY_HOURS, ChronoUnit.HOURS))
                .used(false)
                .createdAt(Instant.now())
                .build();
        tokenRepository.save(verificationToken);
        emailService.sendVerificationEmail(user.getEmail(), tokenValue);
    }


    @Override
    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationToken verificationToken = tokenRepository.findByToken(token).
                orElseThrow(() -> new IllegalArgumentException("Invalid verification token."));

        if(verificationToken.isUsed()){
            throw new IllegalArgumentException("This verification token is already been used.");
        }

        if(verificationToken.getExpiresAt().isBefore(Instant.now())){
            throw new IllegalArgumentException("This verification token has expired. Please request a new one.");
        }

        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);

        verificationToken.setUsed(true);
        tokenRepository.save(verificationToken);
    }
}
