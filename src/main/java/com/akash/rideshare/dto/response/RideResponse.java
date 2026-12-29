package com.akash.rideshare.dto.response;

import com.akash.rideshare.entity.RideStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
public class RideResponse {

    private Long rideId;
    private UUID driverId;
    private String driverName;
    private String fromAddress;
    private String toAddress;
    private Double distanceKm;
    private LocalDate departureDate;
    private LocalTime departureTime;
    private Integer totalSeats;
    private Integer availableSeats;
    private BigDecimal pricePerSeat;
    private RideStatus rideStatus;
    private LocalDateTime createdAt;

}