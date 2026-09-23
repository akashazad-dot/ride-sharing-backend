package com.akash.rideshare.controller;

import com.akash.rideshare.common.dto.ApiResponse;
import com.akash.rideshare.dto.UpdateDriverLocationRequest;
import com.akash.rideshare.dto.response.DriverLocationResponse;
import com.akash.rideshare.entity.DriverLocation;
import com.akash.rideshare.mapper.DriverLocationMapper;
import com.akash.rideshare.service.DriverLocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/drivers/location")
@RequiredArgsConstructor
public class DriverLocationController {
    private final DriverLocationService driverLocationService;
    private final DriverLocationMapper driverLocationMapper;

    @PutMapping
    public ResponseEntity<ApiResponse<DriverLocationResponse>> updateDriverLocation(@Valid @RequestBody UpdateDriverLocationRequest request){
        DriverLocation driverLocation = driverLocationService.updateLocation(
                request.getLatitude(),
                request.getLongitude()
        );

        DriverLocationResponse response = driverLocationMapper.toDriverLocationResponse(driverLocation);

        ApiResponse<DriverLocationResponse> apiResponse = ApiResponse.<DriverLocationResponse>builder()
                .success(true)
                .message("Driver location updated successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<DriverLocationResponse>> getDriverLocation(){

        DriverLocation driverLocation = driverLocationService.getCurrentLocation();

        DriverLocationResponse response = driverLocationMapper.toDriverLocationResponse(driverLocation);

        ApiResponse<DriverLocationResponse> apiResponse = ApiResponse.<DriverLocationResponse>builder()
                .success(true)
                .message("Driver location fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }
}
