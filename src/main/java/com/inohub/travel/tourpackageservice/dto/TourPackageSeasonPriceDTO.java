package com.inohub.travel.tourpackageservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageSeasonPriceDTO {
    @NotNull(message = "Seasons price starting month missing")
    private Integer startMonth;  // 1 = Jan
    @NotNull(message = "Seasons price ending month missing")
    private Integer endMonth;    // 12 = Dec
    @NotNull(message = "Seasons price value missing")
    private Double price;
    private Boolean isActive = true;
}