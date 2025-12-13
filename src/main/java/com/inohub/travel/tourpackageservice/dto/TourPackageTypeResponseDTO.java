package com.inohub.travel.tourpackageservice.dto;

import com.inohub.travel.tourpackageservice.enums.TourType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TourPackageTypeResponseDTO {
    private String id;
    private TourType tourType;
    private String carTypes;
    private String hotelType;
    private List<String> sampleHotelImageUrls;
    private List<String> sampleCarImageUrls;
    private List<TourPackageSeasonPriceResponseDTO> seasonPrices;
}
