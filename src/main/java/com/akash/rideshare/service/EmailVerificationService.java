package com.akash.rideshare.service;

import com.akash.rideshare.user.entity.User;

public interface EmailVerificationService {

    void createAndSendVerificationToken(User user);

    void verifyEmail(String token);
}
