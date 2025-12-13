package com.inohub.travel.tourpackageservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageSearchResponse {
    private Long id;
    private String title;
    private String description;
    private Integer durationDays;
    private String thumbnailUrl;
    private Double price;
}