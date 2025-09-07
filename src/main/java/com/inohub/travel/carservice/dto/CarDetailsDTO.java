package com.inohub.travel.carservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarDetailsDTO {
    private String driverName;
    private String carNumber;
    private String carColor;
    private String driverNumber;
}
