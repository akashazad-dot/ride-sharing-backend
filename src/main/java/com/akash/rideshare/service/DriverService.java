package com.akash.rideshare.service;

import com.akash.rideshare.dto.response.DriverDashboardResponse;
import com.akash.rideshare.dto.response.DriverRatingResponse;
import com.akash.rideshare.dto.response.ReviewResponse;

import java.util.List;
import java.util.UUID;

public interface DriverService {
    DriverRatingResponse getDriverRatingByDriverId(UUID driverId);

    List<ReviewResponse> getDriverReviews(UUID driverId);

    DriverDashboardResponse getDriverDashboard(UUID driverId);

    void goOnline();

    void goOffline();


}
