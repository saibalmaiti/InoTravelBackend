package com.inohub.travel.carservice.dto;

import com.inohub.travel.carservice.entity.CarPackageInclusion;
import com.inohub.travel.carservice.entity.CarPackageItinerary;
import com.inohub.travel.common.entity.Destination;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarPackageDetailsResponse {
    private long packageId;
    private String title;
    private String description;
    private Integer durationDays;
    private String thumbnailUrl;
    private String pickupLocation;
    private String dropLocation;
    private Destination destination;
    private List<PackageInclusionResponse> includedFeatures;
    private List<PackageInclusionResponse> excludedFeatures;
    private List<ItineraryResponse> itineraries;
    private List<CarDetailsResponse> carDetails;
}
