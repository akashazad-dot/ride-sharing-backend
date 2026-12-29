package com.akash.rideshare.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {
    private long totalUsers;
    private long totalDrivers;
    private long totalPassengers;
    private long pendingVehicleVerifications;
    private long totalRides;
    private long scheduledRides;
    private long activeRides;
    private long completedRides;
    private long cancelledRides;
}
