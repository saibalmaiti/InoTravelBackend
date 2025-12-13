package com.inohub.travel.tourpackageservice.dto;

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
public class TourPackageCreateDTO {
    @NotBlank(message = "Package title is missing")
    private String title;
    @NotBlank(message = "Package description is missing")
    private String description;
    @NotNull(message = "Package duration is missing")
    private Integer durationDays;
    @NotBlank(message = "Package thumbnail is missing")
    private String thumbnailUrl;
    @NotBlank(message = "Package pickup locations are missing")
    private String pickupLocation;
    @NotNull(message = "Package destination details is missing")
    @Valid
    private DestinationDTO destination;
    @NotBlank(message = "Package drop locations are missing")
    private String dropLocation;
    private String note;
    private Boolean isActive = true;

    @NotNull(message = "Package inclusion exclusion list is empty")
    @Valid
    private List<TourPackageInclusionDTO> inclusions;
    @NotNull(message = "Package Itinerary is missing")
    @Valid
    private List<TourPackageItineraryDTO> itineraries;
    @NotNull(message = "Package type is empty")
    @Valid
    private List<TourPackageTypeDTO> types;

}
