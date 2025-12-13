package com.inohub.travel.tourpackageservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTourPackageRequestDTO {
    @NotNull
    private Long packageId;
    private String title;
    private String description;
    private String thumbnailUrl;
    private String pickupLocation;
    private String dropLocation;
    private DestinationDTO destination;
    private List<TourPackageInclusionDTO> inclusions;
    private List<TourPackageItineraryDTO> itineraries;
}
