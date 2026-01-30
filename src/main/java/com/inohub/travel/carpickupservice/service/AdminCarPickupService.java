package com.inohub.travel.carpickupservice.service;

import com.inohub.travel.carpickupservice.dto.*;
import com.inohub.travel.carpickupservice.entity.PickUpBooking;
import com.inohub.travel.carpickupservice.entity.PickUpCarDetails;
import com.inohub.travel.carpickupservice.entity.PickUpDropLocations;
import com.inohub.travel.carpickupservice.entity.PickupRoute;
import com.inohub.travel.carpickupservice.mapper.PickupRouteMapper;
import com.inohub.travel.carpickupservice.repo.AdminCarPickupRouteRepo;
import com.inohub.travel.carpickupservice.repo.AdminPickupLocationRepo;
import com.inohub.travel.carpickupservice.repo.PickUpBookingRepo;
import com.inohub.travel.carpickupservice.repo.PickUpCarRepo;
import com.inohub.travel.carservice.enums.CarType;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.partnerservice.entity.CarDetails;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCarPickupService {
    private final AdminCarPickupRouteRepo adminCarPickupRouteRepo;
    private final AdminPickupLocationRepo adminPickupLocationRepo;
    private final PickupRouteMapper pickupRouteMapper;
    private final PickUpBookingRepo pickUpBookingRepo;
    private final PickUpCarRepo pickUpCarRepo;

    @Transactional
    public PickupRoute createPickupRoute(NewPickupRouteRequest newPickupRouteRequest) {
        List<PickUpDropLocations> pickUpDropLocations = resolveLocations(newPickupRouteRequest.getPickUpLocations());
        List<PickUpDropLocations> dropLocations = resolveLocations(newPickupRouteRequest.getDropLocations());
        PickupRoute pickupRoute = new PickupRoute();
        pickupRoute.setName(newPickupRouteRequest.getName());
        pickupRoute.setBasePrice(newPickupRouteRequest.getBasePrice());
        pickupRoute.setPerKmRate(newPickupRouteRequest.getPerKmRate());
        pickupRoute.setPickUpLocations(pickUpDropLocations);
        pickupRoute.setDropLocations(dropLocations);
        pickupRoute.setNumberOfPeople(newPickupRouteRequest.getNumberOfPeople());
        adminCarPickupRouteRepo.save(pickupRoute);
        return pickupRoute;
    }

    private List<PickUpDropLocations> resolveLocations(
            List<PickUpDropLocationsDTO> locationDTOs) {

        // Existing IDs
        List<Long> existingIds = locationDTOs.stream()
                .map(PickUpDropLocationsDTO::getId)
                .filter(Objects::nonNull)
                .toList();

        // Fetch existing entities
        Map<Long, PickUpDropLocations> existingMap =
                adminPickupLocationRepo.findAllById(existingIds)
                        .stream()
                        .collect(Collectors.toMap(
                                PickUpDropLocations::getId,
                                Function.identity()
                        ));

        // New locations (id == null)
        List<PickUpDropLocations> newLocations = locationDTOs.stream()
                .filter(dto -> dto.getId() == null)
                .map(pickupRouteMapper::toPickUpDropLocations)
                .collect(Collectors.toList());

        // Save new locations
        if (!newLocations.isEmpty()) {
            adminPickupLocationRepo.saveAll(newLocations);
        }

        // Merge into final managed list
        List<PickUpDropLocations> result = new ArrayList<>();

        for (PickUpDropLocationsDTO dto : locationDTOs) {
            if (dto.getId() != null) {
                PickUpDropLocations existing = existingMap.get(dto.getId());
                if (existing == null) {
                    throw new IllegalArgumentException(
                            "Invalid location id: " + dto.getId());
                }
                result.add(existing);
            } else {
                // saved entities now have IDs
                result.add(newLocations.remove(0));
            }
        }
        return result;
    }


    public List<PickupRoute> getAllPickupRoute() {
        return adminCarPickupRouteRepo.findAll();
    }

    public List<PickUpDropLocations> getAllPickUpDropLocations() {
        return adminPickupLocationRepo.findAll();
    }

    @Transactional
    public PickupRoute updatePickUpRoute(Long id, UpdatePickUpRoute updatePickUpRoute) {
        PickupRoute pickupRoute = adminCarPickupRouteRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Package id is not right"));
        if (updatePickUpRoute.getName() != null) {
            pickupRoute.setName(updatePickUpRoute.getName());
        }
        if (updatePickUpRoute.getBasePrice() != null) {
            pickupRoute.setBasePrice(updatePickUpRoute.getBasePrice());
        }
        if (updatePickUpRoute.getPerKmRate() != null) {
            pickupRoute.setPerKmRate(updatePickUpRoute.getPerKmRate());
        }
        if (updatePickUpRoute.getIsActive() != null) {
            pickupRoute.setActive(updatePickUpRoute.getIsActive());
        }
        pickupRoute = adminCarPickupRouteRepo.save(pickupRoute);
        return pickupRoute;
    }

    public void deletePickUpRoute(Long id) {
        adminCarPickupRouteRepo.deleteById(id);
    }

    public void deletePickupLocation(Long id) {
        adminPickupLocationRepo.deleteById(id);
    }

    //booking related methods
    public List<AdminPickUpBookingDTO> getAllBookingsByStatus(BookingStatus status) {
        List<PickUpBooking> pickUpBookingList = pickUpBookingRepo.findByJourneyStartDateAfterAndStatus(LocalDateTime.now(), status);
        if(pickUpBookingList.isEmpty())
            return List.of();
        return pickUpBookingList.stream().map(pickupRouteMapper::toPickUpBookingDTO).toList();
    }

    public List<AdminPickUpCarDetailsDTO> getAllAvailableCarsByCapacity(int capacity) {
        List<CarType> types = getEligibleCarTypes(capacity);
        List<PickUpCarDetails> pickUpCarDetailsList = pickUpCarRepo.findAllByIsAvailableIsTrueAndCarDetails_CarTypeInAndCarDetails_IsActiveIsTrue(types);
        if(pickUpCarDetailsList.isEmpty())
            return List.of();
        return pickUpCarDetailsList.stream().map(pickUpCarDetails -> {
            AdminPickUpCarDetailsDTO carDetailsDTO = new AdminPickUpCarDetailsDTO();
            carDetailsDTO.setId(pickUpCarDetails.getId());
            carDetailsDTO.setLatitude(pickUpCarDetails.getLatitude());
            carDetailsDTO.setLongitude(pickUpCarDetails.getLongitude());
            CarDetails carDetails = pickUpCarDetails.getCarDetails();
            carDetailsDTO.setCarModel(carDetails.getCarModel());
            carDetailsDTO.setCarPlateNumber(carDetails.getCarPlateNumber());
            carDetailsDTO.setDriverName(carDetails.getDriverName());
            carDetailsDTO.setDriverPhoneNumber(carDetails.getDriverPhoneNumber());
            carDetailsDTO.setAcAvailable(carDetails.getAcAvailable());
            return carDetailsDTO;
        }).toList();
    }

    private List<CarType> getEligibleCarTypes(int capacity) {
        List<CarType> types = new ArrayList<>();

        if (capacity <= 3) {
            types.add(CarType.HATCHBACK);
            types.add(CarType.SEDAN);
            types.add(CarType.SUV);
            types.add(CarType.TEMPO_TRAVELLER);
            types.add(CarType.MINI_BUS);
        }
        else if (capacity <= 4) {
            types.add(CarType.SEDAN);
            types.add(CarType.SUV);
            types.add(CarType.TEMPO_TRAVELLER);
            types.add(CarType.MINI_BUS);
        }
        else if (capacity <= 7) {
            types.add(CarType.SUV);
            types.add(CarType.TEMPO_TRAVELLER);
            types.add(CarType.MINI_BUS);
        }
        else if (capacity <= 12) {
            types.add(CarType.TEMPO_TRAVELLER);
            types.add(CarType.MINI_BUS);
        }
        else {
            types.add(CarType.MINI_BUS);
        }

        return types;
    }

    public Long countPendingBooking() {
        return pickUpBookingRepo.countByJourneyStartDateAfterAndStatus(LocalDateTime.now(), BookingStatus.PENDING);
    }

    public void cancelBooking(Long bookingId) {
        PickUpBooking pickUpBooking = pickUpBookingRepo.findById(bookingId).orElseThrow(()->new RuntimeException("Booking not found"));
        pickUpBooking.setStatus(BookingStatus.CANCELLED);
        pickUpBookingRepo.save(pickUpBooking);
        //todo: notification to user
    }

    @Transactional
    public void assignCar(Long bookingId, Long carId) {
        PickUpBooking pickUpBooking = pickUpBookingRepo.findById(bookingId).orElseThrow(()->new RuntimeException("Booking not found"));
        PickUpCarDetails pickUpCarDetails = pickUpCarRepo.findById(carId).orElseThrow(()->new RuntimeException("Car not found"));
        if(!pickUpCarDetails.getIsAvailable())
            throw new RuntimeException("Car is not available");
        pickUpBooking.setCarDetails(pickUpCarDetails);
        pickUpBooking.setStatus(BookingStatus.CONFIRMED);
        pickUpBookingRepo.save(pickUpBooking);
        pickUpCarDetails.setIsAvailable(false);
        pickUpCarRepo.save(pickUpCarDetails);
        //todo: notification to user and partner
    }
}
