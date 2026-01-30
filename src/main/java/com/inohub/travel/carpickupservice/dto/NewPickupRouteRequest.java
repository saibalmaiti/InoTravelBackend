package com.inohub.travel.carpickupservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewPickupRouteRequest {
    @NotBlank(message = "Route name shouldn't be empty")
    private String name;
    @NotEmpty(message = "Base price shouldn't be empty")
    private Double basePrice;
    @NotEmpty(message = "Base price shouldn't be empty")
    private Double perKmRate;
    private Boolean isActive;
    @NotEmpty(message = "Number of people should not be empty")
    private Integer numberOfPeople;
    @NotEmpty(message = "pickup locations shouldn't be empty")
    List<PickUpDropLocationsDTO> pickUpLocations;
    @NotEmpty(message = "drop locations shouldn't be empty")
    List<PickUpDropLocationsDTO> dropLocations;
}
