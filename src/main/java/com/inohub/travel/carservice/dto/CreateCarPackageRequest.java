package com.inohub.travel.carservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateCarPackageRequest {

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private Integer durationDays;

    @NotBlank
    private String thumbnailUrl;

    @NotBlank
    private String pickupLocation;

    @NotBlank
    private String dropLocation;

    @NotNull
    @Valid
    private DestinationDTO destination;

    @NotNull
    @Valid
    private List<ItineraryDTO> itineraries;

    private List<String> includedFeatures;

    private List<String> excludedFeatures;

    @Valid
    @NotNull
    private List<CarTypeDTO> carDetails;
}
