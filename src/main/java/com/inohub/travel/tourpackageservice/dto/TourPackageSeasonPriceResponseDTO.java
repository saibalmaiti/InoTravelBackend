package com.inohub.travel.tourpackageservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageSeasonPriceResponseDTO {
    private Long id;
    private Integer startMonth;
    private Integer endMonth;
    private Double price;
    private Boolean isActive;
}
