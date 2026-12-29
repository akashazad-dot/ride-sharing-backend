package com.akash.rideshare.controller;

import com.akash.rideshare.common.dto.ApiResponse;
import com.akash.rideshare.dto.BookSeatRequest;
import com.akash.rideshare.dto.CreateRideRequest;
import com.akash.rideshare.dto.response.DriverLocationResponse;
import com.akash.rideshare.dto.response.RideBookingResponse;
import com.akash.rideshare.dto.response.RideResponse;
import com.akash.rideshare.entity.DriverLocation;
import com.akash.rideshare.entity.Ride;
import com.akash.rideshare.entity.RideBooking;
import com.akash.rideshare.mapper.DriverLocationMapper;
import com.akash.rideshare.mapper.RideMapper;
import com.akash.rideshare.service.RideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.math.BigDecimal;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/rides")
@RequiredArgsConstructor
public class RideController {

    private final RideService rideService;
    private final RideMapper rideMapper;
    private final DriverLocationMapper driverLocationMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<RideResponse>> createRide(@Valid @RequestBody CreateRideRequest request) {
        Ride ride = rideService.createRide(request);
        RideResponse response = rideMapper.toRideResponse(ride);

        ApiResponse<RideResponse> apiResponse = ApiResponse.<RideResponse>builder()
                .success(true)
                .message("Ride created successfully.")
                .data(response)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<RideResponse>>> searchRides(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false, defaultValue = "1") Integer seats,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "departureTime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<RideResponse> response = rideService
                .searchRides(from, to, date, seats, maxPrice, pageable)
                .map(rideMapper::toRideResponse);

        ApiResponse<Page<RideResponse>> apiResponse = ApiResponse.<Page<RideResponse>>builder()
                .success(true)
                .message("Matching rides fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }
    @PostMapping("/{rideId}/book")
    public ResponseEntity<ApiResponse<RideBookingResponse>> bookSeat(
            @PathVariable Long rideId,
            @Valid @RequestBody BookSeatRequest request) {

        RideBooking booking = rideService.bookSeat(rideId, request);
        RideBookingResponse response = rideMapper.toBookingResponse(booking);

        ApiResponse<RideBookingResponse> apiResponse = ApiResponse.<RideBookingResponse>builder()
                .success(true)
                .message("Seat booking request submitted successfully.")
                .data(response)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @PostMapping("/bookings/{bookingId}/accept")
    public ResponseEntity<ApiResponse<RideBookingResponse>> acceptBooking(@PathVariable Long bookingId) {
        RideBooking booking = rideService.acceptBooking(bookingId);
        RideBookingResponse response = rideMapper.toBookingResponse(booking);

        ApiResponse<RideBookingResponse> apiResponse = ApiResponse.<RideBookingResponse>builder()
                .success(true)
                .message("Booking request accepted.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/bookings/{bookingId}/reject")
    public ResponseEntity<ApiResponse<RideBookingResponse>> rejectBooking(@PathVariable Long bookingId) {
        RideBooking booking = rideService.rejectBooking(bookingId);
        RideBookingResponse response = rideMapper.toBookingResponse(booking);

        ApiResponse<RideBookingResponse> apiResponse = ApiResponse.<RideBookingResponse>builder()
                .success(true)
                .message("Booking request rejected.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/bookings/{bookingId}/cancel")
    public ResponseEntity<ApiResponse<RideBookingResponse>> cancelBooking(@PathVariable Long bookingId) {
        RideBooking booking = rideService.cancelBooking(bookingId);
        RideBookingResponse response = rideMapper.toBookingResponse(booking);

        ApiResponse<RideBookingResponse> apiResponse = ApiResponse.<RideBookingResponse>builder()
                .success(true)
                .message("Booking cancelled successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/{rideId}/start")
    public ResponseEntity<ApiResponse<RideResponse>> startRide(@PathVariable Long rideId) {
        Ride ride = rideService.startRide(rideId);
        RideResponse response = rideMapper.toRideResponse(ride);

        ApiResponse<RideResponse> apiResponse = ApiResponse.<RideResponse>builder()
                .success(true)
                .message("Ride started successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/{rideId}/complete")
    public ResponseEntity<ApiResponse<RideResponse>> completeRide(@PathVariable Long rideId) {
        Ride ride = rideService.completeRide(rideId);
        RideResponse response = rideMapper.toRideResponse(ride);

        ApiResponse<RideResponse> apiResponse = ApiResponse.<RideResponse>builder()
                .success(true)
                .message("Ride completed successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/{rideId}/cancel")
    public ResponseEntity<ApiResponse<RideResponse>> cancelRide(@PathVariable Long rideId) {
        Ride ride = rideService.cancelRide(rideId);
        RideResponse response = rideMapper.toRideResponse(ride);

        ApiResponse<RideResponse> apiResponse = ApiResponse.<RideResponse>builder()
                .success(true)
                .message("Ride cancelled successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/my-created")
    public ResponseEntity<ApiResponse<List<RideResponse>>> getMyCreatedRides() {
        List<RideResponse> response = rideService.getMyCreatedRides()
                .stream()
                .map(rideMapper::toRideResponse)
                .toList();

        ApiResponse<List<RideResponse>> apiResponse = ApiResponse.<List<RideResponse>>builder()
                .success(true)
                .message("Created rides fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<ApiResponse<List<RideBookingResponse>>> getMyBookings() {
        List<RideBookingResponse> response = rideService.getMyBookings()
                .stream()
                .map(rideMapper::toBookingResponse)
                .toList();

        ApiResponse<List<RideBookingResponse>> apiResponse = ApiResponse.<List<RideBookingResponse>>builder()
                .success(true)
                .message("Bookings fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/{rideId}/bookings")
    public ResponseEntity<ApiResponse<List<RideBookingResponse>>> getRideBookings(@PathVariable Long rideId) {
        List<RideBookingResponse> response = rideService.getRideBookings(rideId)
                .stream()
                .map(rideMapper::toBookingResponse)
                .toList();

        ApiResponse<List<RideBookingResponse>> apiResponse = ApiResponse.<List<RideBookingResponse>>builder()
                .success(true)
                .message("Ride bookings fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/{rideId}/driver-location")
    public ResponseEntity<ApiResponse<DriverLocationResponse>> getDriverLocation(@PathVariable Long rideId) {
        DriverLocation driverLocation = rideService.getDriverLocation(rideId);
        DriverLocationResponse response = driverLocationMapper.toDriverLocationResponse(driverLocation);

        ApiResponse<DriverLocationResponse> apiResponse = ApiResponse.<DriverLocationResponse>builder()
                .success(true)
                .message("Driver location fetched successfully.")
                .data(response)
                .build();

        return ResponseEntity.ok(apiResponse);
    }
}