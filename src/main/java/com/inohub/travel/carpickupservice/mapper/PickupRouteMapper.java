package com.inohub.travel.carpickupservice.mapper;

import com.inohub.travel.carpickupservice.dto.AdminPickUpBookingDTO;
import com.inohub.travel.carpickupservice.dto.AdminPickUpCarDetailsDTO;
import com.inohub.travel.carpickupservice.dto.PickUpDropLocationsDTO;
import com.inohub.travel.carpickupservice.entity.PickUpBooking;
import com.inohub.travel.carpickupservice.entity.PickUpCarDetails;
import com.inohub.travel.carpickupservice.entity.PickUpDropLocations;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PickupRouteMapper {
    PickUpDropLocations toPickUpDropLocations(PickUpDropLocationsDTO pickUpDropLocationsDTO);

    AdminPickUpBookingDTO toPickUpBookingDTO(PickUpBooking pickUpBooking);

}
