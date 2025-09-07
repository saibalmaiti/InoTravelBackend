package com.inohub.travel.carservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CancelCarPackageBookingRequest {
    @NotBlank
    private String bookingGroupCode;
    private String cancelReason;
}
