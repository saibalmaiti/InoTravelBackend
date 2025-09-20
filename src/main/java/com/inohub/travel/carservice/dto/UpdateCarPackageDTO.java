package com.inohub.travel.carservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCarPackageDTO {
    @NotNull
    private Long packageId;
    private String title;
    private String description;
    private String thumbnailUrl;
    private String pickupLocation;
    private String dropLocation;
    private DestinationDTO destination;
    private List<PackageInclusionResponse> includedFeatures;
    private List<PackageInclusionResponse> excludedFeatures;
    private List<UpdateItineraryDTO> itineraries;
    private List<UpdateCarDetailsDTO> carDetails;
}
