package com.inohub.travel.partnerservice.dto;

import com.inohub.travel.carservice.enums.CarType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCarRequest {
    @NotNull(message = "A car id should be passed to update")
    private Long carId;
    private CarType carType;
    private String carModel;
    private String carPlateNumber;
    private Boolean acAvailable;
    private String driverName;
    private String driverPhoneNumber;
    private String driverLicenseNumber;
}
