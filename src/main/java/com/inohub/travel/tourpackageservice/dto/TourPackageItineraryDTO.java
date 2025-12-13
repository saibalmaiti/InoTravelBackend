package com.inohub.travel.tourpackageservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageItineraryDTO {
    @NotNull(message = "Tour itinerary day is missing")
    private Integer dayNumber;
    @NotBlank(message = "Tour itinerary title is missing")
    private String title;
    @NotBlank(message = "Tour itinerary description is missing")
    private String description;
    @NotBlank(message = "Tour itinerary image is missing")
    private String imageUrl;
}