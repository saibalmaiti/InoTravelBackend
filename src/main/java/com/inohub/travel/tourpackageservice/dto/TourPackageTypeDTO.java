package com.inohub.travel.tourpackageservice.dto;

import com.inohub.travel.tourpackageservice.enums.TourType;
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
public class TourPackageTypeDTO {
    @NotNull(message = "Tour package type missing")
    private TourType tourType; // e.g., BUDGET, PREMIUM
    @NotBlank(message = "Tour package car types are missing")
    private String carTypes;
    @NotBlank(message = "Tour package hotel types are missing")
    private String hotelType;
    @NotBlank(message = "Tour package sample hotel image are missing")
    private String sampleHotelImageUrls;  // comma-separated or JSON
    @NotBlank(message = "Tour package sample car image are missing")
    private String sampleCarImageUrls;    // comma-separated or JSON

    @NotNull(message = "Tour package price list is missing")
    @Valid
    private List<TourPackageSeasonPriceDTO> seasonPrices;
}