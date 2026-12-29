package com.akash.rideshare.controller;

import com.akash.rideshare.common.dto.ApiResponse;
import com.akash.rideshare.dto.response.DriverDashboardResponse;
import com.akash.rideshare.dto.response.DriverProfileResponse;
import com.akash.rideshare.dto.response.DriverRatingResponse;
import com.akash.rideshare.dto.response.ReviewResponse;
import com.akash.rideshare.service.DriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/drivers")
@RequiredArgsConstructor
public class DriverController {
    private final DriverService driverService;

    @GetMapping("/{driverId}/rating")
    public ResponseEntity<ApiResponse<DriverRatingResponse>> getDriverRating(@PathVariable UUID driverId) {
        DriverRatingResponse response = driverService.getDriverRatingByDriverId(driverId);

        ApiResponse<DriverRatingResponse> apiResponse = ApiResponse.<DriverRatingResponse>builder()
                .success(true)
                .message("Driver rating fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/{driverId}/reviews")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getDriverReview(@PathVariable UUID driverId){
        List<ReviewResponse> response = driverService.getDriverReviews(driverId);

        ApiResponse<List<ReviewResponse>> apiResponse = ApiResponse.<List<ReviewResponse>>builder()
                .success(true)
                .message("Driver reviews fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/{driverId}/dashboard")
    public ResponseEntity<ApiResponse<DriverDashboardResponse>> getDriverDashboard(@PathVariable UUID driverId){
        DriverDashboardResponse response = driverService.getDriverDashboard(driverId);

        ApiResponse<DriverDashboardResponse> apiResponse = ApiResponse.<DriverDashboardResponse>builder()
                .success(true)
                .message("Driver dashboard fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/online")
    public ResponseEntity<ApiResponse<Void>> goOnline(){
        driverService.goOnline();

        ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                .success(true)
                .message("Driver is now online.")
                .data(null)
                .build();

        return ResponseEntity.ok(apiResponse);

    }

    @PostMapping("/offline")
    public ResponseEntity<ApiResponse<Void>> goOffline(){
        driverService.goOffline();

        ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                .success(true)
                .message("Driver is now offline.")
                .data(null)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/{driverId}/profile")
    public ResponseEntity<ApiResponse<DriverProfileResponse>> getDriverProfile(@PathVariable UUID driverId) {
        DriverProfileResponse response = driverService.getDriverProfile(driverId);

        ApiResponse<DriverProfileResponse> apiResponse = ApiResponse.<DriverProfileResponse>builder()
                .success(true)
                .message("Driver profile fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }
}
