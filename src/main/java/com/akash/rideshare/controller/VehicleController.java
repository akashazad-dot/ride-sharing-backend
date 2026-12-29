package com.akash.rideshare.controller;

import com.akash.rideshare.common.dto.ApiResponse;
import com.akash.rideshare.dto.CreateVehicleRequest;
import com.akash.rideshare.dto.response.VehicleResponse;
import com.akash.rideshare.entity.Vehicle;
import com.akash.rideshare.mapper.VehicleMapper;
import com.akash.rideshare.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;
    private final VehicleMapper vehicleMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<VehicleResponse>> createVehicle(@Valid @RequestBody CreateVehicleRequest request) {
        Vehicle vehicle = vehicleService.createVehicle(request);
        VehicleResponse response = vehicleMapper.toVehicleResponse(vehicle);

        ApiResponse<VehicleResponse> apiResponse = ApiResponse.<VehicleResponse>builder()
                .success(true)
                .message("Vehicle and driving license registered successfully.")
                .data(response)
                .build();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiResponse);
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<VehicleResponse>> getMyVehicle() {
        Vehicle vehicle = vehicleService.getMyVehicle();
        VehicleResponse response = vehicleMapper.toVehicleResponse(vehicle);

        ApiResponse<VehicleResponse> apiResponse = ApiResponse.<VehicleResponse>builder()
                .success(true)
                .message("Vehicle fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }
}