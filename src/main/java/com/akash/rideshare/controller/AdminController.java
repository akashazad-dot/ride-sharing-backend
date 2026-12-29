package com.akash.rideshare.controller;

import com.akash.rideshare.common.dto.ApiResponse;
import com.akash.rideshare.dto.ResolveComplaintRequest;
import com.akash.rideshare.dto.VerifyVehicleRequest;
import com.akash.rideshare.dto.response.AdminDashboardResponse;
import com.akash.rideshare.dto.response.AdminRideResponse;
import com.akash.rideshare.dto.response.ComplaintResponse;
import com.akash.rideshare.entity.*;
import com.akash.rideshare.service.AdminService;
import com.akash.rideshare.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.akash.rideshare.user.enums.Role;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.<AdminDashboardResponse>builder()
                .success(true)
                .message("Admin dashboard metrics fetched successfully.")
                .data(adminService.getDashboardMetrics())
                .build());
    }

    @GetMapping("/vehicles/pending")
    public ResponseEntity<ApiResponse<List<Vehicle>>> getPendingVehicles() {
        return ResponseEntity.ok(ApiResponse.<List<Vehicle>>builder()
                .success(true)
                .message("Pending vehicles fetched successfully.")
                .data(adminService.getPendingVehicles())
                .build());
    }

    @PutMapping("/vehicles/{vehiclesId}/verify")
    public ResponseEntity<ApiResponse<Vehicle>> verifyVehicle(@PathVariable("vehiclesId") Long vehiclesId,@Valid @RequestBody VerifyVehicleRequest request) {
        return ResponseEntity.ok(ApiResponse.<Vehicle>builder()
                .success(true)
                .message("Vehicle verification status updated to " + request.getStatus())
                .data(adminService.verifyVehicle(vehiclesId,request.getStatus()))
                .build());
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<User>>> getAllUsers(
            @RequestParam(required = false)Role role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
            ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.<Page<User>>builder()
                .success(true)
                .message("Users fetched successfully.")
                .data(adminService.getAllUsers(role,pageable))
                .build());
    }
    @GetMapping("/rides")
    public ResponseEntity<ApiResponse<Page<AdminRideResponse>>> getAllRides(
            @RequestParam(required = false) RideStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.<Page<AdminRideResponse>>builder()
                .success(true)
                .message("Rides fetched successfully.")
                .data(adminService.getAllRides(status, pageable))
                .build());
    }

    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse<Page<ComplaintResponse>>> getComplaints(
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.<Page<ComplaintResponse>>builder()
                .success(true)
                .message("Complaints fetched successfully.")
                .data(adminService.getComplaints(status, pageable))
                .build());
    }

    @PutMapping("/complaints/{complaintId}/resolve")
    public ResponseEntity<ApiResponse<ComplaintResponse>> resolveComplaint(
            @PathVariable Long complaintId,
            @Valid @RequestBody ResolveComplaintRequest request) {
        return ResponseEntity.ok(ApiResponse.<ComplaintResponse>builder()
                .success(true)
                .message("Complaint marked as " + request.getStatus())
                .data(adminService.resolveComplaint(complaintId, request.getStatus(), request.getAdminNotes()))
                .build());
    }
}
