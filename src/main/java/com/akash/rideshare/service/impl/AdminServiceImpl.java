package com.akash.rideshare.service.impl;

import com.akash.rideshare.common.exception.InvalidRideStateException;
import com.akash.rideshare.dto.response.AdminDashboardResponse;
import com.akash.rideshare.dto.response.AdminRideResponse;
import com.akash.rideshare.dto.response.ComplaintResponse;
import com.akash.rideshare.entity.*;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.enums.Role;
import com.akash.rideshare.service.AdminService;
import com.akash.rideshare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final RideRepository rideRepository;
    private final ComplaintRepository complaintRepository;

    @Override
    public AdminDashboardResponse getDashboardMetrics(){
        return AdminDashboardResponse.builder()
                .totalUsers(userRepository.count())
                .totalDrivers(userRepository.countByRole(Role.DRIVER))
                .totalPassengers(userRepository.countByRole(Role.PASSENGER))
                .pendingVehicleVerifications(vehicleRepository.countByVerificationStatus(VerificationStatus.PENDING))
                .totalRides(rideRepository.count())
                .scheduledRides(rideRepository.countByRideStatus(RideStatus.SCHEDULED))
                .activeRides(rideRepository.countByRideStatus(RideStatus.STARTED))
                .completedRides(rideRepository.countByRideStatus(RideStatus.COMPLETED))
                .cancelledRides(rideRepository.countByRideStatus(RideStatus.CANCELLED))
                .build();
    }

    @Override
    public List<Vehicle> getPendingVehicles(){
        return vehicleRepository.findByVerificationStatus(VerificationStatus.PENDING);
    }

    @Transactional
    @Override
    public Vehicle verifyVehicle(Long vehicleId, VerificationStatus status){
        if(status == VerificationStatus.PENDING){
            throw new InvalidRideStateException("Status must be APPROVED or REJECTED.");
        }

        Vehicle vehicle =  vehicleRepository.findById(vehicleId)
                .orElseThrow(()-> new InvalidRideStateException("Vehicle not found."));

        vehicle.setVerificationStatus(status);
        return vehicleRepository.save(vehicle);
    }

    @Override
    public Page<User> getAllUsers(Role role, Pageable pageable){
        return(role !=null)
                ? userRepository.findByRole(role, pageable)
                : userRepository.findAll(pageable);
    }

    @Override
    public Page<AdminRideResponse> getAllRides(RideStatus status, Pageable pageable) {
        Page<Ride> page = (status != null)
                ? rideRepository.findByRideStatus(status, pageable)
                : rideRepository.findAll(pageable);

        return page.map(r -> AdminRideResponse.builder()
                .rideId(r.getId())
                .driverId(r.getDriver().getId())
                .driverName(r.getDriver().getFullName())
                .fromAddress(r.getFromLocation().getAddress())
                .toAddress(r.getToLocation().getAddress())
                .distanceKm(r.getDistanceKm())
                .departureDate(r.getDepartureDate())
                .departureTime(r.getDepartureTime())
                .totalSeats(r.getTotalSeats())
                .availableSeats(r.getAvailableSeats())
                .pricePerSeat(r.getPricePerSeat())
                .rideStatus(r.getRideStatus())
                .createdAt(r.getCreatedAt())
                .build());
    }
    @Override
    public Page<ComplaintResponse> getComplaints(ComplaintStatus status,Pageable pageable){
        Page<Complaint> page = (status!=null)
                ? complaintRepository.findByStatus(status, pageable)
                : complaintRepository.findAll(pageable);

        return page.map(this::toComplaintResponse);
    }

    @Transactional
    @Override
    public ComplaintResponse resolveComplaint(Long complaintId, ComplaintStatus status, String adminNotes) {
        if(status == ComplaintStatus.OPEN){
            throw new InvalidRideStateException("Status must be APPROVED or DISMISSED.");
        }

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(()-> new InvalidRideStateException("Complaint not found."));

        complaint.setStatus(status);
        complaint.setAdminNotes(adminNotes);
        complaint.setResolvedAt(LocalDateTime.now());

        return toComplaintResponse(complaintRepository.save(complaint));
    }

    private ComplaintResponse toComplaintResponse(Complaint c) {
        return ComplaintResponse.builder()
                .id(c.getId())
                .rideId(c.getRide().getId())
                .reporterId(c.getReporter().getId())
                .reporterName(c.getReporter().getFullName())
                .reporterEmail(c.getReporter().getEmail())
                .description(c.getDescription())
                .status(c.getStatus())
                .adminNotes(c.getAdminNotes())
                .createdAt(c.getCreatedAt())
                .resolvedAt(c.getResolvedAt())
                .build();
    }
}
