package com.inohub.travel.tourpackageservice.dto;

import com.inohub.travel.tourpackageservice.enums.TourType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageTypeDTO {

    private TourType tourType;       // e.g., BUDGET, PREMIUM
    private String carTypes;
    private String hotelType;
    private String sampleHotelImageUrls;  // comma-separated or JSON
    private String sampleCarImageUrls;    // comma-separated or JSON

    private List<TourPackageSeasonPriceDTO> seasonPrices;
}