package com.inohub.travel.tourpackageservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageResponseDTO {
    private Long id;
    private String title;
    private String description;
    private Integer durationDays;
    private String thumbnailUrl;
    private String pickupLocation;
    private DestinationDTO destination;
    private String dropLocation;
    private String note;
    private Boolean isActive;
    private List<String> included;
    private List<String> excluded;
    private List<TourPackageItineraryResponseDTO> itineraries;
    private List<TourPackageTypeResponseDTO> tourPackageTypes;
}
