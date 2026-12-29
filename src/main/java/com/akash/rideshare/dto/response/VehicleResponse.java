package com.akash.rideshare.dto.response;

import com.akash.rideshare.entity.VerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {

    private Long id;
    private String vehicleNumber;
    private String vehicleModel;
    private String vehicleColor;
    private Integer totalSeats;
    private String licenseNumber;
    private String licenseDocumentUrl;
    private VerificationStatus verificationStatus;
    private boolean active;
}