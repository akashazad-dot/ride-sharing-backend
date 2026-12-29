package com.akash.rideshare.service;

public interface PasswordResetService {

    void sendResetCode(String email);

    void resetPassword(String email,String code,String newPassword);

}
