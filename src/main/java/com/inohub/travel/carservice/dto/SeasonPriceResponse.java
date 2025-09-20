package com.inohub.travel.carservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeasonPriceResponse {
    private Long seasonPriceId;
    private Integer startMonth;
    private Integer endMonth;
    private Double price;
    private Boolean isActive;
}
