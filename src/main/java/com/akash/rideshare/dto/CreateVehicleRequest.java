package com.akash.rideshare.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateVehicleRequest {

    @NotBlank(message = "Vehicle number is required")
    private String vehicleNumber;

    @NotBlank(message = "Vehicle model is required")
    private String vehicleModel;

    @NotBlank(message = "Vehicle color is required")
    private String vehicleColor;

    @NotNull(message = "Total seats is required")
    @Min(value = 1, message = "Vehicle must have at least 1 passenger seat")
    @Max(value = 8,message = "Vehicle cannot exceed 8 passenger seats")
    private Integer TotalSeats;

    @NotBlank(message = "Driving license number is required")
    private String licenseNumber;

    @NotBlank(message = "Driving license document URL is required")
    private String licenseDocumentUrl;
}
