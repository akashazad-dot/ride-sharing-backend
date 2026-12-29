package com.akash.rideshare.service;

import com.akash.rideshare.dto.response.AdminDashboardResponse;
import com.akash.rideshare.dto.response.AdminRideResponse;
import com.akash.rideshare.dto.response.ComplaintResponse;
import com.akash.rideshare.entity.ComplaintStatus;
import com.akash.rideshare.entity.Ride;
import com.akash.rideshare.entity.RideStatus;
import com.akash.rideshare.entity.Vehicle;
import com.akash.rideshare.entity.VerificationStatus;
import com.akash.rideshare.user.entity.User;
import com.akash.rideshare.user.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AdminService {

    AdminDashboardResponse getDashboardMetrics();
    List<Vehicle> getPendingVehicles();
    Vehicle verifyVehicle(Long vehicleId, VerificationStatus status);
    Page<User> getAllUsers(Role role, Pageable pageable);
    Page<AdminRideResponse> getAllRides(RideStatus status, Pageable pageable);
    Page<ComplaintResponse> getComplaints(ComplaintStatus status,Pageable pageable);
    ComplaintResponse resolveComplaint(Long complaintId,ComplaintStatus status,String adminNotes);

}
