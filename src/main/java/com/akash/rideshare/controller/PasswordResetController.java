package com.akash.rideshare.controller;

import com.akash.rideshare.common.dto.ApiResponse;
import com.akash.rideshare.dto.ResetPasswordRequest;
import com.akash.rideshare.entity.ForgotPasswordRequest;
import com.akash.rideshare.service.PasswordResetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class PasswordResetController {
    private final PasswordResetService passwordResetService;

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request){
        passwordResetService.sendResetCode(request.getEmail());
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("If an account with that email exists, a 6-digit reset code has been sent.")
                .data(null)
                .build());
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request){
        passwordResetService.resetPassword(
                request.getEmail(),
                request.getCode(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Password has been reset successfully. You can now log in with your new password.")
                .data(null)
                .build());
    }
}
