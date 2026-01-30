package com.inohub.travel.carpickupservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePickUpRoute {
    private String name;
    private Double basePrice;
    private Double perKmRate;
    private Boolean isActive;
}
