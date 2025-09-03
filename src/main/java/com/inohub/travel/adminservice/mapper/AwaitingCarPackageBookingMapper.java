package com.inohub.travel.adminservice.mapper;

import com.inohub.travel.adminservice.dto.AwaitingCarPackageBookingDTO;
import com.inohub.travel.adminservice.dto.AwaitingHotelBookingDTO;
import com.inohub.travel.carservice.entity.CarPackage;
import com.inohub.travel.carservice.entity.CarPackageBooking;
import com.inohub.travel.carservice.entity.CarType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AwaitingCarPackageBookingMapper {


    default AwaitingCarPackageBookingDTO toAwaitingCarPackageBookingDTO(CarPackageBooking carPackageBooking) {
        CarPackage carPackage = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType().getCarPackage();
        CarType carType = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType().getCarType();
        AwaitingCarPackageBookingDTO awaitingCarPackageBookingDTO = new AwaitingCarPackageBookingDTO();
        awaitingCarPackageBookingDTO.setBookingId(carPackageBooking.getId());
        awaitingCarPackageBookingDTO.setBookingGroupCode(carPackageBooking.getBookingGroupCode());
        awaitingCarPackageBookingDTO.setPackageName(carPackage.getTitle());
        awaitingCarPackageBookingDTO.setDestination(carPackage.getDestination().getName() + ", " + carPackage.getDestination().getState());
        awaitingCarPackageBookingDTO.setPickUpLocation(carPackage.getPickupLocation());
        awaitingCarPackageBookingDTO.setDropOffLocation(carPackage.getDropLocation());
        awaitingCarPackageBookingDTO.setJourneyDate(carPackageBooking.getJourneyStartDate());
        awaitingCarPackageBookingDTO.setDurationDays(carPackage.getDurationDays());
        awaitingCarPackageBookingDTO.setCarModel(carType.getCarName());
        awaitingCarPackageBookingDTO.setTotalPrice(carPackageBooking.getTotalPrice());
        return awaitingCarPackageBookingDTO;
    }
}
