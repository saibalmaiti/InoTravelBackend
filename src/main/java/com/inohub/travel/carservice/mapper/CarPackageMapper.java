package com.inohub.travel.carservice.mapper;

import com.inohub.travel.carservice.dto.*;
import com.inohub.travel.carservice.entity.CarPackage;
import com.inohub.travel.carservice.entity.CarPackageItinerary;
import com.inohub.travel.carservice.entity.CarPackageSeasonPrice;
import com.inohub.travel.carservice.entity.CarType;
import com.inohub.travel.common.entity.Destination;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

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

    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "carPackageCarType", ignore = true)
    CarPackageSeasonPrice toCarPackageSeasonPrice(SeasonPriceDTO seasonPriceDTO);

}
