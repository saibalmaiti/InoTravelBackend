package com.inohub.travel.tourpackageservice.mapper;

import com.inohub.travel.tourpackageservice.dto.*;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.tourpackageservice.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TourPackageMapper {
    @Mapping(target = "id", ignore = true)
    Destination toDestination(DestinationDTO destinationDTO);

    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "tourPackageTypes", ignore = true)
    @Mapping(target = "tourPackageItineraries", ignore = true)
    @Mapping(target = "tourPackageInclusions", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "destination", ignore = true)
    TourPackage toTourPackage(TourPackageCreateDTO tourPackageCreateDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tourPackage", ignore = true)
    TourPackageItinerary toTourPackageItinerary(TourPackageItineraryDTO tourPackageItineraryDTO);

    @Mapping(target = "tourPackage", ignore = true)
    @Mapping(target = "id", ignore = true)
    TourPackageInclusion toTourPackageInclusion(TourPackageInclusionDTO tourPackageInclusionDTO);

    @Mapping(target = "tourPackageType", ignore = true)
    @Mapping(target = "id", ignore = true)
    TourPackageSeasonPrice toTourPackageSeasonPrice(TourPackageSeasonPriceDTO tourPackageSeasonPriceDTO);

    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "tourPackageSeasonPrices", ignore = true)
    @Mapping(target = "tourPackage", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    TourPackageType toTourPackageType(TourPackageTypeDTO tourPackageTypeDTO);

    @Mapping(target = "packageId", source = "id")
    TourPackageListResponseDTO toTourPackageListResponseDTO(TourPackage tourPackage);

    DestinationDTO toDestinationDTO(Destination destination);

    TourPackageItineraryResponseDTO toTourPackageItineraryResponseDTO(TourPackageItinerary itinerary);

    @Mapping(target = "seasonPrices", ignore = true)
    @Mapping(target = "sampleHotelImageUrls", ignore = true)
    @Mapping(target = "sampleCarImageUrls", ignore = true)
    TourPackageTypeResponseDTO toTourPackageTypeResponseDTO(TourPackageType tourPackageType);

    TourPackageSeasonPriceResponseDTO toTourPackageSeasonPriceResponseDTO(TourPackageSeasonPrice tourPackageSeasonPrice);
}
