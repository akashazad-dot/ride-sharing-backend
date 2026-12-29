package com.akash.rideshare.service;

public interface EmailService {
    void sendPasswordResetEmail(String toEmail, String resetCode, int expiryMinutes);

    void sendVerificationEmail(String toEmail, String token);
}
