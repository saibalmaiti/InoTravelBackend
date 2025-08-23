package com.inohub.travel.carservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeasonPriceDTO {
    @NotNull
    @Min(1)
    @Max(12)
    private Integer startMonth;

    @NotNull
    @Min(1)
    @Max(12)
    private Integer endMonth;

    @NotNull
    private Double price;
}
