package com.akash.rideshare.dto;

import com.akash.rideshare.entity.VerificationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyVehicleRequest {

    @NotNull(message = "Verification status is required")
    private VerificationStatus status;
}
