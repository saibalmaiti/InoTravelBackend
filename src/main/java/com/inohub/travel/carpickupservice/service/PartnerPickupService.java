package com.inohub.travel.carpickupservice.service;

import com.inohub.travel.carpickupservice.dto.PickUpCarCurrentBookingDTO;
import com.inohub.travel.carpickupservice.entity.PickUpBooking;
import com.inohub.travel.carpickupservice.entity.PickUpCarDetails;
import com.inohub.travel.carpickupservice.entity.PickUpDropLocations;
import com.inohub.travel.carpickupservice.repo.AdminPickupLocationRepo;
import com.inohub.travel.carpickupservice.repo.PickUpBookingRepo;
import com.inohub.travel.carpickupservice.repo.PickUpCarRepo;
import com.inohub.travel.carpickupservice.repo.PublicCarPickUpRouteRepo;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.common.exception.ResourceNotFoundException;
import com.inohub.travel.common.exception.UnAuthorizedAccessException;
import com.inohub.travel.partnerservice.entity.CarDetails;
import com.inohub.travel.partnerservice.service.PartnerCarService;
import com.inohub.travel.profileservice.entity.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerPickupService {
    private final PartnerCarService partnerCarService;
    private final PickUpCarRepo pickUpCarRepo;
    private final PickUpBookingRepo pickUpBookingRepo;
    private final AdminPickupLocationRepo adminPickupLocationRepo;
    @Transactional
    public void registerCarForPickup(Long carId, String partnerId) {
        CarDetails carDetails = partnerCarService.getCarById(carId, partnerId);
        if(!carDetails.getPartner().getId().equals(partnerId))
            throw new UnAuthorizedAccessException("The car doesn't belong to the partner");
        PickUpCarDetails pickUpCarDetails = new PickUpCarDetails();
        pickUpCarDetails.setCarDetails(carDetails);
        pickUpCarDetails.setLatitude(-91.0);
        pickUpCarDetails.setLongitude(-181.0);
        pickUpCarDetails.setIsAvailable(true);
        pickUpCarRepo.save(pickUpCarDetails);
    }

    public void updateCarLocation(Long carId, double latitude, double longitude) {
        PickUpCarDetails pickUpCarDetails = pickUpCarRepo.findById(carId).orElseThrow(() -> new ResourceNotFoundException("Car not found with Id"));
        pickUpCarDetails.setLatitude(latitude);
        pickUpCarDetails.setLongitude(longitude);
        pickUpCarRepo.save(pickUpCarDetails);
    }

    public void updateCarStatus(Long carId, Boolean status) {
        PickUpCarDetails pickUpCarDetails = pickUpCarRepo.findById(carId).orElseThrow(() -> new ResourceNotFoundException("Car not found with Id"));
        pickUpCarDetails.setIsAvailable(status);
        pickUpCarRepo.save(pickUpCarDetails);
    }

    public PickUpCarCurrentBookingDTO getCurrentBooking(Long carId) {
        PickUpBooking pickUpBooking = pickUpBookingRepo.findFirstByCarDetails_IdAndJourneyStartDateGreaterThanEqualAndStatusOrderByJourneyStartDateAsc(carId, LocalDateTime.now(), BookingStatus.CONFIRMED).orElseThrow(
                () -> new ResourceNotFoundException("No Current Booking found"));
        PickUpDropLocations pickUpDropLocations = adminPickupLocationRepo.findByName(pickUpBooking.getPickUpLocation()).orElse(null);
        User user = pickUpBooking.getUser();
        PickUpCarCurrentBookingDTO pickUpCarCurrentBookingDTO = new PickUpCarCurrentBookingDTO();
        pickUpCarCurrentBookingDTO.setBookingId(pickUpBooking.getBookingGroupCode());
        pickUpCarCurrentBookingDTO.setPickUpLocation(pickUpBooking.getPickUpLocation());
        pickUpCarCurrentBookingDTO.setDropOffLocation(pickUpBooking.getDropOffLocation());
        pickUpCarCurrentBookingDTO.setJourneyDateTime(pickUpBooking.getJourneyStartDate());
        pickUpCarCurrentBookingDTO.setPrice(pickUpBooking.getPrice());
        if(pickUpDropLocations != null) {
            pickUpCarCurrentBookingDTO.setPickUpLatitude(pickUpDropLocations.getLat());
            pickUpCarCurrentBookingDTO.setPickUpLongitude(pickUpDropLocations.getLng());
        }
        if(user != null) {
            pickUpCarCurrentBookingDTO.setUserPhoneNumber(user.getPhoneNumber());
            pickUpCarCurrentBookingDTO.setUserName(user.getName());
        }
        return pickUpCarCurrentBookingDTO;
    }

    public List<PickUpCarCurrentBookingDTO> getAllBookings(Long carId) {
        List<PickUpBooking> pickUpBookingList = pickUpBookingRepo.findByCarDetails_Id(carId);
        List<PickUpCarCurrentBookingDTO> pickUpCarCurrentBookingDTOList = null;
        if(!pickUpBookingList.isEmpty()) {
            pickUpCarCurrentBookingDTOList = pickUpBookingList.stream().map(pickUpBooking -> {
                PickUpCarCurrentBookingDTO pickUpCarCurrentBookingDTO = new PickUpCarCurrentBookingDTO();
                pickUpCarCurrentBookingDTO.setBookingId(pickUpBooking.getBookingGroupCode());
                pickUpCarCurrentBookingDTO.setPickUpLocation(pickUpBooking.getPickUpLocation());
                pickUpCarCurrentBookingDTO.setDropOffLocation(pickUpBooking.getDropOffLocation());
                pickUpCarCurrentBookingDTO.setJourneyDateTime(pickUpBooking.getJourneyStartDate());
                pickUpCarCurrentBookingDTO.setPrice(pickUpBooking.getPrice());
                return pickUpCarCurrentBookingDTO;
            }).toList();
        }
        return pickUpCarCurrentBookingDTOList;
    }

    @Transactional
    public void finishTrip(Long carId, String tripId) {
        PickUpCarDetails pickUpCarDetails = pickUpCarRepo.findById(carId).orElseThrow(() -> new ResourceNotFoundException("Car not found with Id"));
        PickUpBooking pickUpBooking = pickUpBookingRepo.findByBookingGroupCode(tripId).orElseThrow(()->new ResourceNotFoundException("Booking not found with Id"));
        if(!pickUpBooking.getCarDetails().getId().equals(pickUpCarDetails.getId())) {
            throw new UnsupportedOperationException("You are not allowed to finish this trip");
        }
        pickUpCarDetails.setIsAvailable(true);
        pickUpCarRepo.save(pickUpCarDetails);
        pickUpBooking.setStatus(BookingStatus.COMPLETED);
        pickUpBookingRepo.save(pickUpBooking);
    }
}
