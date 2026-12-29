package com.akash.rideshare.service.impl;

import com.akash.rideshare.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    @Override
    public void sendPasswordResetEmail(String toEmail, String resetCode, int expiryMinutes) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("RideShare - Password Reset Code");
        message.setText(
                "Hi,\n\n"
                        + "Your password reset code is: " + resetCode + "\n"
                        + "This code will expire in " + expiryMinutes + " minutes.\n\n"
                        + "If you did not request a password reset, you can safely ignore this email."
        );

        mailSender.send(message);
        log.info("Password reset email sent to {}", toEmail);
    }

    @Async
    @Override
    public void sendVerificationEmail(String toEmail, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Verify your RideShare account email");
        message.setText("Welcome to RideShare!\n\n"
                + "Your email verification token is:\n" + token + "\n\n"
                + "This token will expire in 24 hours.");

        mailSender.send(message);
        log.info("Verification email sent to {}", toEmail);
    }
}