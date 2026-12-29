package com.akash.rideshare.dto;

import com.akash.rideshare.entity.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResolveComplaintRequest {
    @NotNull(message = "Status is required(RESOLVED or DISMISSED)")
    private ComplaintStatus status;

    @Size(max = 500, message = "Admin notes cannot exceed 500 Characters")
    private String adminNotes;
}
