package com.inohub.travel.tourpackageservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageSeasonPriceDTO {
    private Integer startMonth;  // 1 = Jan
    private Integer endMonth;    // 12 = Dec
    private Double price;
    private Boolean isActive = true;
}