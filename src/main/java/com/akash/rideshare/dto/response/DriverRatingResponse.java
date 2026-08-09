package com.akash.rideshare.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class DriverRatingResponse {
    private UUID driverId;

    private String driverName;

    private Double averageRating;

    private Long totalReviews;
}
