package com.inohub.travel.carpickupservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminPickUpCarDetailsDTO {
    private Long id;
    private Double latitude;
    private Double longitude;
    private String carModel;
    private String carPlateNumber;
    private String driverName;
    private String driverPhoneNumber;
    private Boolean acAvailable;
}
