package com.akash.rideshare.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class DriverDashboardResponse {

    private UUID driverId;

    private String driverName;

    private Long totalRides;

    private Long completedRides;

    private Long cancelledRides;

    private Double averageRatings;

    private Long totalReview;

    private BigDecimal totalEarnings;
}
