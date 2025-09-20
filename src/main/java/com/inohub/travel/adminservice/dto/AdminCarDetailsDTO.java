package com.inohub.travel.adminservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inohub.travel.carservice.enums.CarType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdminCarDetailsDTO {
    private Long carId;
    private CarType carType;
    private String carModel;
    private String carPlateNumber;
    private Boolean acAvailable;
    private String driverName;
    private String driverPhoneNumber;
    private String driverLicenseNumber;
    private Boolean isActive;
}
