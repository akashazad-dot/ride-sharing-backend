package com.akash.rideshare.auth.controller;
import com.akash.rideshare.auth.dto.LoginRequest;
import com.akash.rideshare.auth.dto.LoginResponse;
import com.akash.rideshare.auth.dto.RegisterRequest;
import com.akash.rideshare.common.dto.ApiResponse;
import com.akash.rideshare.common.exception.UserNotFoundException;
import com.akash.rideshare.dto.VerifyOtpRequest;
import com.akash.rideshare.service.EmailVerificationService;
import com.akash.rideshare.service.PhoneVerificationService;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import com.akash.rideshare.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final EmailVerificationService emailVerificationService;
    private final PhoneVerificationService phoneVerificationService;
    private final UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> registerUser(@Valid @RequestBody RegisterRequest request) {
        userService.registerUser(request);

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("User registered successfully")
                .data(null)
                .build();
        return ResponseEntity.ok(response);

    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> loginUser(@Valid @RequestBody LoginRequest request) {
        LoginResponse loginResponse=userService.loginUser(request);

        ApiResponse<LoginResponse> response= ApiResponse.<LoginResponse>builder()
                .success(true)
                .message("Login successful")
                .data(loginResponse)
                .build();

        return ResponseEntity.ok(response);

    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@RequestParam String token) {
        emailVerificationService.verifyEmail(token);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Email verified successfully. You can now log in.")
                .data(null)
                .build());
    }

    @PostMapping("/send-phone-otp")
    public ResponseEntity<ApiResponse<Void>> sendPhoneOtp(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found."));
        phoneVerificationService.sendOtp(user);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("OTP sent to your registered phone number.")
                .data(null)
                .build());
    }

    @PostMapping("/verify-phone-otp")
    public ResponseEntity<ApiResponse<Void>> verifyPhoneOtp(
            Authentication authentication,
            @Valid @RequestBody VerifyOtpRequest request) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found."));
        phoneVerificationService.verifyOtp(user, request.getCode());
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Phone number verified successfully.")
                .data(null)
                .build());
    }
}
