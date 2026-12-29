package com.akash.rideshare.service.impl;

import com.akash.rideshare.common.exception.InvalidRideStateException;
import com.akash.rideshare.common.exception.RideAlreadyActiveException;
import com.akash.rideshare.common.exception.RideNotFoundException;
import com.akash.rideshare.common.exception.UserNotFoundException;
import com.akash.rideshare.dto.BookSeatRequest;
import com.akash.rideshare.dto.CreateRideRequest;
import com.akash.rideshare.entity.*;
import com.akash.rideshare.notification.enums.NotificationType;
import com.akash.rideshare.notification.service.NotificationService;
import com.akash.rideshare.service.DistanceCalculationService;
import com.akash.rideshare.service.RideService;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RideServiceImpl implements RideService {

    private final RideRepository rideRepository;
    private final RideBookingRepository rideBookingRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final DriverLocationRepository driverLocationRepository;
    private final NotificationService notificationService;
    private final DistanceCalculationService distanceCalculationService;

    @Transactional
    @Override
    public Ride createRide(CreateRideRequest request) {
        User driver = getCurrentUser();

        if (!driver.isPhoneVerified()) {
            throw new IllegalStateException("Please verify your phone number before publishing a ride.");
        }

        Vehicle vehicle = vehicleRepository.findByDriverId(driver.getId())
                .orElseThrow(() -> new InvalidRideStateException("Register your vehicle and driving license before creating a ride."));

        if (!vehicle.isActive()) {
            throw new InvalidRideStateException("Your vehicle is inactive.");
        }

        if (request.getAvailableSeats() > vehicle.getTotalSeats()) {
            throw new InvalidRideStateException("Available seats cannot exceed your vehicle's seat capacity (" + vehicle.getTotalSeats() + ").");
        }

        double rawDistance = distanceCalculationService.calculateDistance(
                request.getFromLocation(),
                request.getToLocation()
        );

        if (rawDistance < 0.5) {
            throw new InvalidRideStateException("Origin and destination must be at least 0.5 km apart.");
        }

        double roundedDistance = Math.round(rawDistance * 10.0) / 10.0;

        Ride ride = new Ride();
        ride.setDriver(driver);
        ride.setFromLocation(request.getFromLocation());
        ride.setToLocation(request.getToLocation());
        ride.setDistanceKm(roundedDistance);
        ride.setDepartureDate(request.getDepartureDate());
        ride.setDepartureTime(request.getDepartureTime());
        ride.setTotalSeats(request.getAvailableSeats());
        ride.setAvailableSeats(request.getAvailableSeats());
        ride.setPricePerSeat(request.getPricePerSeat());
        ride.setRideStatus(RideStatus.SCHEDULED);
        ride.setCreatedAt(LocalDateTime.now());

        return rideRepository.save(ride);
    }

    @Override
    public Page<Ride> searchRides(String from, String to, LocalDate date, Integer seats, BigDecimal maxPrice, Pageable pageable) {
        int requestedSeats = (seats == null || seats < 1) ? 1 : seats;
        return rideRepository.searchScheduledRides(
                from.trim(),
                to.trim(),
                date,
                requestedSeats,
                maxPrice,
                pageable
        );
    }

    @Transactional
    @Override
    public RideBooking bookSeat(Long rideId, BookSeatRequest request) {
        User passenger = getCurrentUser();

        if (!passenger.isPhoneVerified()) {
            throw new IllegalStateException("Please verify your phone number before booking a ride.");
        }
        Ride ride = getRideById(rideId);



        if (ride.getDriver().getId().equals(passenger.getId())) {
            throw new InvalidRideStateException("You cannot book a seat on your own ride.");
        }

        if (ride.getRideStatus() != RideStatus.SCHEDULED) {
            throw new InvalidRideStateException("Seats can only be booked on SCHEDULED rides.");
        }

        if (ride.getAvailableSeats() < request.getSeatsBooked()) {
            throw new InvalidRideStateException("Not enough available seats. Remaining: " + ride.getAvailableSeats());
        }

        rideBookingRepository.findByRideIdAndPassengerId(rideId, passenger.getId())
                .ifPresent(existing -> {
                    if (existing.getBookingStatus() == BookingStatus.PENDING || existing.getBookingStatus() == BookingStatus.ACCEPTED) {
                        throw new RideAlreadyActiveException("You already have an active booking request for this ride.");
                    }
                });

        BigDecimal totalPrice = ride.getPricePerSeat().multiply(BigDecimal.valueOf(request.getSeatsBooked()));

        RideBooking booking = new RideBooking();
        booking.setRide(ride);
        booking.setPassenger(passenger);
        booking.setSeatsBooked(request.getSeatsBooked());
        booking.setTotalPrice(totalPrice);
        booking.setBookingStatus(BookingStatus.PENDING);
        booking.setPaymentStatus(PaymentStatus.PENDING);
        booking.setBookedAt(LocalDateTime.now());

        RideBooking savedBooking = rideBookingRepository.save(booking);

        notificationService.createNotification(
                ride.getId(),
                NotificationType.RIDE_BOOKED,
                "New Seat Request",
                passenger.getFullName() + " requested " + request.getSeatsBooked() + " seat(s) for your ride.",
                ride.getDriver().getId()
        );

        return savedBooking;
    }

    @Transactional
    @Override
    public RideBooking acceptBooking(Long bookingId) {
        User driver = getCurrentUser();
        RideBooking booking = getBookingById(bookingId);
        Ride ride = booking.getRide();

        validateAssignedDriver(ride, driver);

        if (ride.getRideStatus() != RideStatus.SCHEDULED) {
            throw new InvalidRideStateException("Cannot accept bookings once the ride has started or ended.");
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new InvalidRideStateException("Only PENDING booking requests can be accepted.");
        }

        if (ride.getAvailableSeats() < booking.getSeatsBooked()) {
            throw new InvalidRideStateException("Not enough seats left on this ride to accept this booking.");
        }

        ride.setAvailableSeats(ride.getAvailableSeats() - booking.getSeatsBooked());
        rideRepository.save(ride);

        booking.setBookingStatus(BookingStatus.ACCEPTED);
        booking.setRespondedAt(LocalDateTime.now());
        RideBooking savedBooking = rideBookingRepository.save(booking);

        notificationService.createNotification(
                ride.getId(),
                NotificationType.RIDE_ACCEPTED,
                "Seat Request Accepted",
                "Your request for " + booking.getSeatsBooked() + " seat(s) has been accepted by " + driver.getFullName() + ".",
                booking.getPassenger().getId()
        );

        return savedBooking;
    }

    @Transactional
    @Override
    public RideBooking rejectBooking(Long bookingId) {
        User driver = getCurrentUser();
        RideBooking booking = getBookingById(bookingId);
        Ride ride = booking.getRide();

        validateAssignedDriver(ride, driver);

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new InvalidRideStateException("Only PENDING booking requests can be rejected.");
        }

        booking.setBookingStatus(BookingStatus.REJECTED);
        booking.setRespondedAt(LocalDateTime.now());
        RideBooking savedBooking = rideBookingRepository.save(booking);

        notificationService.createNotification(
                ride.getId(),
                NotificationType.RIDE_CANCELLED,
                "Seat Request Rejected",
                driver.getFullName() + " declined your seat request.",
                booking.getPassenger().getId()
        );

        return savedBooking;
    }

    @Transactional
    @Override
    public RideBooking cancelBooking(Long bookingId) {
        User passenger = getCurrentUser();
        RideBooking booking = getBookingById(bookingId);
        Ride ride = booking.getRide();

        if (!booking.getPassenger().getId().equals(passenger.getId())) {
            throw new AccessDeniedException("You can only cancel your own booking.");
        }

        if (ride.getRideStatus() != RideStatus.SCHEDULED) {
            throw new InvalidRideStateException("Cannot cancel booking after the ride has started.");
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING && booking.getBookingStatus() != BookingStatus.ACCEPTED) {
            throw new InvalidRideStateException("This booking cannot be cancelled.");
        }

        if (booking.getBookingStatus() == BookingStatus.ACCEPTED) {
            ride.setAvailableSeats(ride.getAvailableSeats() + booking.getSeatsBooked());
            rideRepository.save(ride);
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        RideBooking savedBooking = rideBookingRepository.save(booking);

        notificationService.createNotification(
                ride.getId(),
                NotificationType.RIDE_CANCELLED,
                "Seat Booking Cancelled",
                passenger.getFullName() + " cancelled their booking (" + booking.getSeatsBooked() + " seat(s)).",
                ride.getDriver().getId()
        );

        return savedBooking;
    }

    @Transactional
    @Override
    public Ride startRide(Long rideId) {
        User driver = getCurrentUser();
        Ride ride = getRideById(rideId);

        validateAssignedDriver(ride, driver);

        if (ride.getRideStatus() != RideStatus.SCHEDULED) {
            throw new InvalidRideStateException("Only SCHEDULED rides can be started.");
        }

        rideRepository.findByDriverIdAndRideStatusIn(driver.getId(), List.of(RideStatus.STARTED))
                .ifPresent(active -> {
                    throw new RideAlreadyActiveException("You already have a ride in progress.");
                });

        ride.setRideStatus(RideStatus.STARTED);
        ride.setStartedAt(LocalDateTime.now());
        Ride savedRide = rideRepository.save(ride);

        List<RideBooking> bookings = rideBookingRepository.findByRideIdOrderByBookedAtDesc(rideId);
        for (RideBooking booking : bookings) {
            if (booking.getBookingStatus() == BookingStatus.PENDING) {
                booking.setBookingStatus(BookingStatus.REJECTED);
                booking.setRespondedAt(LocalDateTime.now());
                rideBookingRepository.save(booking);
            } else if (booking.getBookingStatus() == BookingStatus.ACCEPTED) {
                notificationService.createNotification(
                        savedRide.getId(),
                        NotificationType.RIDE_STARTED,
                        "Ride Started",
                        "Your ride from " + ride.getFromLocation().getAddress() + " has started.",
                        booking.getPassenger().getId()
                );
            }
        }

        return savedRide;
    }

    @Transactional
    @Override
    public Ride completeRide(Long rideId) {
        User driver = getCurrentUser();
        Ride ride = getRideById(rideId);

        validateAssignedDriver(ride, driver);

        if (ride.getRideStatus() != RideStatus.STARTED) {
            throw new InvalidRideStateException("Only STARTED rides can be completed.");
        }

        ride.setRideStatus(RideStatus.COMPLETED);
        ride.setCompletedAt(LocalDateTime.now());
        Ride savedRide = rideRepository.save(ride);

        List<RideBooking> acceptedBookings = rideBookingRepository.findByRideIdAndBookingStatusIn(
                rideId, List.of(BookingStatus.ACCEPTED)
        );

        for (RideBooking booking : acceptedBookings) {
            booking.setPaymentStatus(PaymentStatus.COMPLETED);
            rideBookingRepository.save(booking);

            notificationService.createNotification(
                    savedRide.getId(),
                    NotificationType.RIDE_COMPLETED,
                    "Ride Completed",
                    "Your ride to " + ride.getToLocation().getAddress() + " is complete. Rate your driver!",
                    booking.getPassenger().getId()
            );
        }

        return savedRide;
    }

    @Transactional
    @Override
    public Ride cancelRide(Long rideId) {
        User driver = getCurrentUser();
        Ride ride = getRideById(rideId);

        validateAssignedDriver(ride, driver);

        if (ride.getRideStatus() != RideStatus.SCHEDULED) {
            throw new InvalidRideStateException("Only SCHEDULED rides can be cancelled.");
        }

        ride.setRideStatus(RideStatus.CANCELLED);
        ride.setCancelledAt(LocalDateTime.now());
        Ride savedRide = rideRepository.save(ride);

        List<RideBooking> activeBookings = rideBookingRepository.findByRideIdAndBookingStatusIn(
                rideId, List.of(BookingStatus.PENDING, BookingStatus.ACCEPTED)
        );

        for (RideBooking booking : activeBookings) {
            booking.setBookingStatus(BookingStatus.CANCELLED);
            booking.setCancelledAt(LocalDateTime.now());
            rideBookingRepository.save(booking);

            notificationService.createNotification(
                    savedRide.getId(),
                    NotificationType.RIDE_CANCELLED,
                    "Ride Cancelled by Driver",
                    "The ride from " + ride.getFromLocation().getAddress() + " to " + ride.getToLocation().getAddress() + " was cancelled.",
                    booking.getPassenger().getId()
            );
        }

        return savedRide;
    }

    @Override
    public List<Ride> getMyCreatedRides() {
        User driver = getCurrentUser();
        return rideRepository.findByDriverIdOrderByDepartureDateDescDepartureTimeDesc(driver.getId());
    }

    @Override
    public List<RideBooking> getMyBookings() {
        User passenger = getCurrentUser();
        return rideBookingRepository.findByPassengerIdOrderByBookedAtDesc(passenger.getId());
    }

    @Override
    public List<RideBooking> getRideBookings(Long rideId) {
        User driver = getCurrentUser();
        Ride ride = getRideById(rideId);
        validateAssignedDriver(ride, driver);
        return rideBookingRepository.findByRideIdOrderByBookedAtDesc(rideId);
    }

    @Override
    public DriverLocation getDriverLocation(Long rideId) {
        User passenger = getCurrentUser();
        Ride ride = getRideById(rideId);

        boolean isAcceptedPassenger = rideBookingRepository.existsByRideIdAndPassengerIdAndBookingStatus(
                rideId, passenger.getId(), BookingStatus.ACCEPTED
        );

        if (!isAcceptedPassenger) {
            throw new AccessDeniedException("Only passengers with an accepted booking can track this ride.");
        }

        return driverLocationRepository.findByDriverId(ride.getDriver().getId())
                .orElseThrow(() -> new InvalidRideStateException("Driver location not available."));
    }

    private Ride getRideById(Long rideId) {
        return rideRepository.findById(rideId)
                .orElseThrow(() -> new RideNotFoundException("Ride not found"));
    }

    private RideBooking getBookingById(Long bookingId) {
        return rideBookingRepository.findById(bookingId)
                .orElseThrow(() -> new RideNotFoundException("Booking not found"));
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private void validateAssignedDriver(Ride ride, User driver) {
        if (!ride.getDriver().getId().equals(driver.getId())) {
            throw new AccessDeniedException("You are not the owner of this ride.");
        }
    }
}