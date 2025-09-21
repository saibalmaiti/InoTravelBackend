package com.inohub.travel.tourpackageservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageItineraryResponseDTO {
    private Integer dayNumber;
    private String title;
    private String description;
    private String imageUrl;
}
