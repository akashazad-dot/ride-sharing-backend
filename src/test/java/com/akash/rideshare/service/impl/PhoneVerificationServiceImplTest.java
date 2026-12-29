package com.akash.rideshare.service.impl;


import com.akash.rideshare.entity.PhoneVerificationToken;
import com.akash.rideshare.entity.PhoneVerificationTokenRepository;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PhoneVerificationServiceImplTest {

    @Mock
    private PhoneVerificationTokenRepository tokenRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PhoneVerificationServiceImpl phoneVerificationService;

    private User unverifiedUser;

    @BeforeEach
    public void setUp() {
        unverifiedUser = new User();
        unverifiedUser.setEmail("amit@gmail.com");
        unverifiedUser.setPhoneNumber("9988888888");
        unverifiedUser.setPhoneVerified(false);
    }

    @Test
    void sendOtp_Success_SavesSixDigitToken() {
        when(tokenRepository.countByUserAndCreatedAtAfter(eq(unverifiedUser),any(Instant.class)))
                .thenReturn(0L);

        phoneVerificationService.sendOtp(unverifiedUser);

        ArgumentCaptor<PhoneVerificationToken> captor = ArgumentCaptor.forClass(PhoneVerificationToken.class);
        verify(tokenRepository).save(captor.capture());

        PhoneVerificationToken saved = captor.getValue();
        assertEquals(6, saved.getOtp().length());
        assertFalse(saved.isUsed());
        assertEquals(unverifiedUser, saved.getUser());
    }

    @Test
    void sendOtp_AlreadyVerified_ThrowsIllegalState() {
        unverifiedUser.setPhoneVerified(true);

        assertThrows(IllegalStateException.class, () -> phoneVerificationService.sendOtp(unverifiedUser));

        verify(tokenRepository, never()).save(any());
    }

    @Test
    void sendOtp_RateLimitExceeded_ThrowsIllegalState(){
        when(tokenRepository.countByUserAndCreatedAtAfter(any(),any(Instant.class)))
                .thenReturn(5L);

        assertThrows(IllegalStateException.class, () -> phoneVerificationService.sendOtp(unverifiedUser));

        verify(tokenRepository, never()).save(any());
    }

    @Test
    void verifyOtp_ValidOtp_MarksUserVerifiedAndTokenUsed(){
        PhoneVerificationToken token = PhoneVerificationToken.builder()
                .otp("123456")
                .user(unverifiedUser)
                .expiresAt(Instant.now().plus(5, ChronoUnit.MINUTES))
                .used(false)
                .createdAt(Instant.now())
                .build();

        when(tokenRepository.findTopByUserAndUsedFalseOrderByCreatedAtDesc(unverifiedUser))
                .thenReturn(Optional.of(token));

        phoneVerificationService.verifyOtp(unverifiedUser,"123456");

        assertTrue(unverifiedUser.isPhoneVerified());
        assertTrue(token.isUsed());
        verify(userRepository).save(unverifiedUser);
        verify(tokenRepository).save(token);
    }
    @Test
    void verifyOtp_ExpiredOtp_ThrowsIllegalState(){
        PhoneVerificationToken toke = PhoneVerificationToken.builder()
                .otp("123456")
                .user(unverifiedUser)
                .expiresAt(Instant.now().minus(1,ChronoUnit.MINUTES))
                .used(false)
                .createdAt(Instant.now().minus(6,ChronoUnit.MINUTES))
                .build();
        when(tokenRepository.findTopByUserAndUsedFalseOrderByCreatedAtDesc(unverifiedUser))
                .thenReturn(Optional.of(toke));

        assertThrows(IllegalStateException.class,
                () -> phoneVerificationService.verifyOtp(unverifiedUser, "123456"));

        assertFalse(unverifiedUser.isPhoneVerified());
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void verifyOtp_InvalidOtp_ThrowsIllegalState(){
        PhoneVerificationToken token = PhoneVerificationToken.builder()
                .otp("123456")
                .user(unverifiedUser)
                .expiresAt(Instant.now().plus(5,ChronoUnit.MINUTES))
                .used(false)
                .createdAt(Instant.now())
                .build();

        when(tokenRepository.findTopByUserAndUsedFalseOrderByCreatedAtDesc(unverifiedUser))
                .thenReturn(Optional.of(token));

        assertThrows(IllegalArgumentException.class, () -> phoneVerificationService.verifyOtp(unverifiedUser, "999999"));

        assertFalse(unverifiedUser.isPhoneVerified());
        assertFalse(token.isUsed());
    }
}
