package com.inohub.travel.partnerservice.mapper;

import com.inohub.travel.partnerservice.dto.AddCarRequest;
import com.inohub.travel.partnerservice.dto.CarDetailsDTO;
import com.inohub.travel.partnerservice.entity.CarDetails;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CarDetailsMapper {

    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "partner", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    CarDetails toCarDetails(AddCarRequest addCarRequest);

    @Mapping(target = "isPickUpAvailable", ignore = true)
    @Mapping(target = "isPickUpActive", ignore = true)
    CarDetailsDTO toCarDetailsDTO(CarDetails carDetails);
}
