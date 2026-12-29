package com.akash.rideshare.controller;


import com.akash.rideshare.common.dto.ApiResponse;
import com.akash.rideshare.common.exception.RideNotFoundException;
import com.akash.rideshare.common.exception.UserNotFoundException;
import com.akash.rideshare.dto.CreateComplaintRequest;
import com.akash.rideshare.dto.response.ComplaintResponse;
import com.akash.rideshare.entity.*;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("api/v1/complaints")
@RequiredArgsConstructor
public class ComplaintController {
    private final ComplaintRepository complaintRepository;
    private final RideRepository rideRepository;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<ComplaintResponse>> submitComplaint(@Valid @RequestBody CreateComplaintRequest request,Authentication authentication){
        User reporter = userRepository.findByEmail(authentication.getName())
                .orElseThrow(()-> new UserNotFoundException("User not found"));

        Ride ride = rideRepository.findById(request.getRideId())
                .orElseThrow(() -> new RideNotFoundException("Ride not found"));

        Complaint complaint = new Complaint();
        complaint.setRide(ride);
        complaint.setReporter(reporter);
        complaint.setDescription(request.getDescription().trim());
        complaint.setStatus(ComplaintStatus.OPEN);
        complaint.setCreatedAt(LocalDateTime.now());

        Complaint saved = complaintRepository.save(complaint);

        ComplaintResponse response = ComplaintResponse.builder()
                .id(saved.getId())
                .rideId(saved.getRide().getId())
                .reporterId(saved.getReporter().getId())
                .reporterName(saved.getReporter().getFullName())
                .reporterEmail(saved.getReporter().getEmail())
                .description(saved.getDescription())
                .status(saved.getStatus())
                .createdAt(saved.getCreatedAt())
                .build();

        return ResponseEntity.ok(ApiResponse.<ComplaintResponse>builder()
                .success(true)
                .message("Complaint submitted successfully.")
                .data(response)
                .build());
    }
}
