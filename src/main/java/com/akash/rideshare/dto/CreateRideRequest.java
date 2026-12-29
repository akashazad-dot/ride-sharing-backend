package com.akash.rideshare.dto;

import com.akash.rideshare.entity.Location;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRideRequest {

    @NotNull(message = "Origin location is required")
    @Valid
    private Location fromLocation;

    @NotNull(message = "Destination location is required")
    @Valid
    private Location toLocation;

    @NotNull(message = "Departure date is required")
    @FutureOrPresent(message = "Departure date cannot be in the past")
    private LocalDate departureDate;

    @NotNull(message = "Departure time is required")
    private LocalTime departureTime;

    @NotNull(message = "Available seats is required")
    @Min(value = 1, message = "At least 1 seat must be available")
    private Integer availableSeats;

    @NotNull(message = "Price per seat is required")
    @DecimalMin(value = "1.0", message = "Price per seat must be greater than 0")
    private BigDecimal pricePerSeat;
}