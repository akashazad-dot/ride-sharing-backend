package com.akash.rideshare.dto.response;

import com.akash.rideshare.entity.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverProfileResponse {

    private UUID driverId;
    private String fullName;
    private boolean online;
    private LocalDateTime memberSince;

    private String vehicleModel;
    private String vehicleColor;
    private String vehicleNumber;
    private Integer totalSeats;
    private VerificationStatus licenseVerificationStatus;

    private Long completedRides;
    private Double averageRating;
    private Long totalReviews;

}
