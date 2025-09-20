package com.inohub.travel.carservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateSeasonPriceDTO {
    private Long seasonPriceId;
    private Double price;
}
