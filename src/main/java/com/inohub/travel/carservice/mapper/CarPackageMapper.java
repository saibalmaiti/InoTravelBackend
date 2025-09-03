package com.inohub.travel.carservice.mapper;

import com.inohub.travel.carservice.dto.*;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.common.entity.Destination;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CarPackageMapper {

    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "destination", ignore = true)
    CarPackage toCarPackage(CreateCarPackageRequest createCarPackageRequest);

    @Mapping(target = "id", ignore = true)
    Destination toDestinationDTO(DestinationDTO destinationDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "carPackage", ignore = true)
    CarPackageItinerary toCarPackageItinerary(ItineraryDTO itineraryDTO);

    @Mapping(target = "isAvailable", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CarType toCarType(CarTypeDTO carTypeDTO);

    @Mapping(target = "validTo", ignore = true)
    @Mapping(target = "validFrom", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "carPackageCarType", ignore = true)
    CarPackageSeasonPrice toCarPackageSeasonPrice(SeasonPriceDTO seasonPriceDTO);

    @Mapping(target = "itineraryId", source = "id")
    ItineraryResponse toItineraryResponse(CarPackageItinerary carPackageItinerary);

    @Mapping(target = "inclusionId", source = "id")
    PackageInclusionResponse toPackageInclusionResponse(CarPackageInclusion carPackageInclusion);

    @Mapping(target = "carPrices", ignore = true)
    @Mapping(target = "carId", source = "id")
    CarDetailsResponse toCarDetailsResponse(CarType carType);

    @Mapping(target = "seasonPriceId", source = "id")
    SeasonPriceResponse toSeasonPriceResponse(CarPackageSeasonPrice carPackageSeasonPrice);

    @Mapping(target = "packageId", source = "id")
    CarPackageDetailsListResponse toCarPackageDetailsListResponse(CarPackage carPackage);

}
