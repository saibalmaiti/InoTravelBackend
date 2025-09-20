package com.inohub.travel.adminservice.mapper;

import com.inohub.travel.adminservice.dto.AdminCarDetailsDTO;
import com.inohub.travel.partnerservice.dto.AddCarRequest;
import com.inohub.travel.partnerservice.dto.CarDetailsDTO;
import com.inohub.travel.partnerservice.entity.CarDetails;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AdminCarDetailsMapper {


    @Mapping(target = "carId", source = "id")
    AdminCarDetailsDTO toAdminCarDetailsDTO(CarDetails carDetails);
}
