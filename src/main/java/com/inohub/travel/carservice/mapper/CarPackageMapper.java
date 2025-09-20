package com.inohub.travel.carservice.mapper;

import com.inohub.travel.carservice.dto.*;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.hotelservice.entity.HotelBookingPayment;
import com.inohub.travel.partnerservice.entity.CarDetails;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.inohub.travel.common.constants.AppConstants.FULL_CAR_PACKAGE_REFUND_LIMIT;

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

    CarPackageBookingPaymentDTO toCarPackageBookingPaymentDTO(CarPackageBookingPayments carPackageBookingPayments);

    default CombinedCarPackageBookingResponseDTO toCombinedCarPackageBookingResponseDto(CarPackageBooking carPackageBooking){
        CarPackage carPackage = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType().getCarPackage();
        CarType carType = carPackageBooking.getCarPackageSeasonPrice().getCarPackageCarType().getCarType();
        List<CarPackageBookingPayments> payments = carPackageBooking.getCarPackageBookingPayments();
        CombinedCarPackageBookingResponseDTO responseDTO = new CombinedCarPackageBookingResponseDTO();
        responseDTO.setCarPackageName(carPackage.getTitle());
        responseDTO.setCarType(carType.getCarType().name());
        responseDTO.setCarModel(carType.getCarName());
        responseDTO.setBookingGroupCode(carPackageBooking.getBookingGroupCode());
        responseDTO.setTotalPrice(carPackageBooking.getTotalPrice());
        responseDTO.setPickUpLocation(carPackage.getPickupLocation());
        responseDTO.setDestination(carPackage.getDestination());
        responseDTO.setStatus(carPackageBooking.getStatus());
        responseDTO.setExpiredAt(carPackageBooking.getExpiryAt());
        List<CarPackageBookingPaymentDTO> paymentDTOS = payments.stream().map(this::toCarPackageBookingPaymentDTO).toList();
        LocalDateTime latestPaidAt = payments.stream()
                .map(CarPackageBookingPayments::getPaidAt)
                .filter(Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);
        responseDTO.setPaidAt(latestPaidAt);
        responseDTO.setPayments(paymentDTOS);
        responseDTO.setDuration(carPackage.getDurationDays());
        responseDTO.setJourneyStartDate(carPackageBooking.getJourneyStartDate());
        //todo:need to add driver details
        if(LocalDate.now().isAfter(carPackageBooking.getJourneyStartDate().minusDays(FULL_CAR_PACKAGE_REFUND_LIMIT)) && carPackageBooking.getPartnerBooking()!=null) {
            CarDetails carDetails = carPackageBooking.getPartnerBooking().getCar();
            CarDetailsDTO carDetailsDTO = new CarDetailsDTO();
            carDetailsDTO.setCarNumber(carDetails.getCarPlateNumber());
            carDetailsDTO.setDriverName(carDetails.getDriverName());
            carDetailsDTO.setDriverNumber(carDetails.getDriverPhoneNumber());
            responseDTO.setCarDetailsDTO(carDetailsDTO);
        }
        return responseDTO;
    }
}
