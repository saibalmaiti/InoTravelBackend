package com.inohub.travel.partnerservice.dto;

import com.inohub.travel.carservice.enums.CarType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddCarRequest {
    @NotNull
    private CarType carType;
    @NotBlank
    private String carModel;
    @NotBlank
    @Pattern(regexp = "^[A-Z]{2}[0-9]{1,2}[A-Z]{0,2}[0-9]{4}$", message = "Invalid car plate number format")
    private String carPlateNumber;
    @NotNull
    private Boolean acAvailable;
    @NotBlank
    private String driverName;
    @NotBlank
    private String driverPhoneNumber;
    @NotBlank
    @Pattern(regexp = "^[A-Z]{2}[0-9]{2}[0-9]{4}[0-9]{7}$", message = "Invalid Indian Driving License number format")
    private String driverLicenseNumber;

}
