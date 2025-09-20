package com.inohub.travel.carservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarPackageSearchResponse {
    private long id;
    private String title;
    private String description;
    private Integer durationDays;
    private String thumbnailUrl;
    private Double price;
}
