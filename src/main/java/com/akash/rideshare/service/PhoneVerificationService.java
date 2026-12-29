package com.akash.rideshare.service;

import com.akash.rideshare.user.entity.User;

public interface PhoneVerificationService {

    void sendOtp(User user);

    void verifyOtp(User user, String otp);
}
