package com.akash.rideshare.dto.response;

import com.akash.rideshare.entity.BookingStatus;
import com.akash.rideshare.entity.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
public class RideBookingResponse {

    private Long bookingId;
    private Long rideId;
    private UUID passengerId;
    private String passengerName;
    private UUID driverId;
    private String driverName;
    private String fromAddress;
    private String toAddress;
    private LocalDate departureDate;
    private LocalTime departureTime;
    private Integer seatsBooked;
    private BigDecimal totalPrice;
    private BookingStatus bookingStatus;
    private PaymentStatus paymentStatus;
    private LocalDateTime bookedAt;
}