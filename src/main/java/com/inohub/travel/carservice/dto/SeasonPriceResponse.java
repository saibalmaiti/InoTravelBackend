package com.inohub.travel.carservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeasonPriceResponse {
    private long seasonPriceId;
    private Integer startMonth;
    private Integer endMonth;
    private Double price;
}
