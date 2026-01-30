package com.inohub.travel.partnerservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.inohub.travel.carservice.enums.CarType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CarDetailsDTO {
    private long id;
    private CarType carType;
    private String carModel;
    private String carPlateNumber;
    private Boolean acAvailable;
    private String driverName;
    private String driverPhoneNumber;
    private String driverLicenseNumber;
    private Boolean isActive;
    private Boolean isPickUpActive;
    private Boolean isPickUpAvailable;
}
