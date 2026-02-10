package com.inohub.travel.carpickupservice.service;

import com.inohub.travel.carpickupservice.dto.BookingConfirmationDTO;
import com.inohub.travel.carpickupservice.dto.MapsResponseDTO;
import com.inohub.travel.carpickupservice.dto.RouteDTO;
import com.inohub.travel.carpickupservice.entity.PickUpBooking;
import com.inohub.travel.carpickupservice.entity.PickUpCarDetails;
import com.inohub.travel.carpickupservice.entity.PickUpDropLocations;
import com.inohub.travel.carpickupservice.entity.PickupRoute;
import com.inohub.travel.carpickupservice.repo.AdminCarPickupRouteRepo;
import com.inohub.travel.carpickupservice.repo.PickUpBookingRepo;
import com.inohub.travel.carpickupservice.repo.PickUpCarRepo;
import com.inohub.travel.carpickupservice.utils.DistanceUtil;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.common.exception.ResourceNotFoundException;
import com.inohub.travel.common.exception.UnAuthorizedAccessException;
import com.inohub.travel.partnerservice.entity.CarDetails;
import com.inohub.travel.profileservice.entity.User;
import com.inohub.travel.profileservice.repository.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class PickUpBookingService {

    private final AdminCarPickupRouteRepo adminCarPickupRouteRepo;
    private final PickUpBookingRepo pickUpBookingRepo;
    private final PickUpCarRepo pickUpCarRepo;
    private final UserRepo userRepo;
    private final DistanceUtil distanceUtil;

    @Transactional
    public BookingConfirmationDTO bookCar(Long routeId, Long pickUpLocationId, Long dropLocationId, LocalDateTime pickUpTime, String uid){
        LocalDateTime now = LocalDateTime.now();

        Duration diff = Duration.between(now, pickUpTime);
        if (diff.isNegative()) {
            throw new IllegalArgumentException("Pickup time cannot be in the past");
        }
        if (diff.toMinutes() < 60) {
            throw new IllegalArgumentException("Pickup time must be at least 1 hour in advance");
        }
        User user = userRepo.findById(uid).orElseThrow(() -> new IllegalArgumentException("No valid user found"));
        String bookingGroupCode = generateBookingGroupCode();
        PickupRoute pickupRoute = adminCarPickupRouteRepo.findById(routeId).orElseThrow(()->new IllegalArgumentException("Route not found"));
        PickUpDropLocations pickUpLocation = pickupRoute.getPickUpLocations().stream().filter(pickUpDropLocations -> Objects.equals(pickUpDropLocations.getId(), pickUpLocationId)).findFirst().get();
        PickUpDropLocations dropLocation = pickupRoute.getDropLocations().stream().filter(pickUpDropLocations -> Objects.equals(pickUpDropLocations.getId(), dropLocationId)).findFirst().get();
        MapsResponseDTO mapsResponseDTO = distanceUtil.calculateHillDistanceKmUsingGoogleMap(pickUpLocation.getLat(), pickUpLocation.getLng(), dropLocation.getLat(), dropLocation.getLng());
        if (mapsResponseDTO != null && mapsResponseDTO.getRoutes() != null && !mapsResponseDTO.getRoutes().isEmpty()) {
            RouteDTO route = mapsResponseDTO.getRoutes().get(0);
            double distance = (route.getDistanceMeters() / 1000.0);
            Double price = pickupRoute.getBasePrice() + (distance * pickupRoute.getPerKmRate());
            PickUpBooking pickUpBooking = new PickUpBooking();
            pickUpBooking.setBookingGroupCode(bookingGroupCode);
            pickUpBooking.setUser(user);
            pickUpBooking.setJourneyStartDate(pickUpTime);
            pickUpBooking.setPrice(price);
            pickUpBooking.setPickUpLocation(pickUpLocation.getName());
            pickUpBooking.setDropOffLocation(dropLocation.getName());
            pickUpBooking.setNumberOfPeople(pickupRoute.getNumberOfPeople());
            pickUpBooking.setDistance(distance);
            pickUpBooking.setEncodedPolyline(route.getPolyline().getEncodedPolyline());
            pickUpBooking.setStatus(BookingStatus.PENDING);

            PickUpBooking booking = pickUpBookingRepo.save(pickUpBooking);

            BookingConfirmationDTO bookingConfirmationDTO = new BookingConfirmationDTO();
            bookingConfirmationDTO.setPickUpLocation(booking.getPickUpLocation());
            bookingConfirmationDTO.setDropLocation(booking.getDropOffLocation());
            bookingConfirmationDTO.setPickUpTime(pickUpTime);
            bookingConfirmationDTO.setNumberOfPeople(booking.getNumberOfPeople());
            bookingConfirmationDTO.setBookingId(booking.getBookingGroupCode());
            bookingConfirmationDTO.setPrice(booking.getPrice());
            bookingConfirmationDTO.setStatus(booking.getStatus().toString());
            bookingConfirmationDTO.setCreatedAt(booking.getCreatedAt());

            return bookingConfirmationDTO;
        }
        else {
            throw new IllegalArgumentException("Google maps api error while finding available routes");
        }
    }

    private String generateBookingGroupCode() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE); // yyyyMMdd
        String randomPart = RandomStringUtils.randomAlphanumeric(6).toUpperCase();
        return "CB-" + date + "-" + randomPart;
    }

    public List<BookingConfirmationDTO> getAllPickUpBookings(String uid) {
        User user = userRepo.findById(uid).orElseThrow(() -> new IllegalArgumentException("No valid user found"));
        List<PickUpBooking> pickUpBookings = pickUpBookingRepo.findAllByUserOrderByJourneyStartDateAsc(user);
        return pickUpBookings.stream().map(pickUpBooking -> {
            BookingConfirmationDTO bookingConfirmationDTO = new BookingConfirmationDTO();

            bookingConfirmationDTO.setId(pickUpBooking.getId());
            bookingConfirmationDTO.setBookingId(pickUpBooking.getBookingGroupCode());
            bookingConfirmationDTO.setPickUpLocation(pickUpBooking.getPickUpLocation());
            bookingConfirmationDTO.setDropLocation(pickUpBooking.getDropOffLocation());
            bookingConfirmationDTO.setPickUpTime(pickUpBooking.getJourneyStartDate());
            bookingConfirmationDTO.setStatus(pickUpBooking.getStatus().toString());
            bookingConfirmationDTO.setCreatedAt(pickUpBooking.getCreatedAt());
            bookingConfirmationDTO.setPrice(pickUpBooking.getPrice());
            bookingConfirmationDTO.setDistance(pickUpBooking.getDistance());
            bookingConfirmationDTO.setEncodedPolyline(pickUpBooking.getEncodedPolyline());
            bookingConfirmationDTO.setNumberOfPeople(pickUpBooking.getNumberOfPeople());
            return bookingConfirmationDTO;
        }).toList();
    }

    public BookingConfirmationDTO getLatestBooking(String uid) {
        User user = userRepo.findById(uid).orElseThrow(() -> new IllegalArgumentException("No valid user found"));
        PickUpBooking pickUpBooking = pickUpBookingRepo.findFirstByUserAndJourneyStartDateGreaterThanEqualAndStatusOrderByJourneyStartDateAsc(user ,LocalDateTime.now(), BookingStatus.PENDING).orElseThrow(() -> new ResourceNotFoundException("No current booking available"));
        BookingConfirmationDTO bookingConfirmationDTO = new BookingConfirmationDTO();
        bookingConfirmationDTO.setId(pickUpBooking.getId());
        bookingConfirmationDTO.setBookingId(pickUpBooking.getBookingGroupCode());
        bookingConfirmationDTO.setPickUpLocation(pickUpBooking.getPickUpLocation());
        bookingConfirmationDTO.setDropLocation(pickUpBooking.getDropOffLocation());
        bookingConfirmationDTO.setPickUpTime(pickUpBooking.getJourneyStartDate());
        bookingConfirmationDTO.setStatus(pickUpBooking.getStatus().toString());
        bookingConfirmationDTO.setCreatedAt(pickUpBooking.getCreatedAt());
        bookingConfirmationDTO.setPrice(pickUpBooking.getPrice());
        bookingConfirmationDTO.setDistance(pickUpBooking.getDistance());
        bookingConfirmationDTO.setEncodedPolyline(pickUpBooking.getEncodedPolyline());
        bookingConfirmationDTO.setNumberOfPeople(pickUpBooking.getNumberOfPeople());
        if(pickUpBooking.getCarDetails() != null) {
            PickUpCarDetails pickUpCarDetails = pickUpBooking.getCarDetails();
            CarDetails carDetails = pickUpCarDetails.getCarDetails();
            bookingConfirmationDTO.setLatitude(pickUpCarDetails.getLatitude());
            bookingConfirmationDTO.setLongitude(pickUpCarDetails.getLongitude());
            bookingConfirmationDTO.setCarModel(carDetails.getCarModel());
            bookingConfirmationDTO.setDriverName(carDetails.getDriverName());
            bookingConfirmationDTO.setDriverPhone(carDetails.getDriverPhoneNumber());
        }
        return bookingConfirmationDTO;
    }

    @Transactional
    public void cancelBooking(String uid, Long bookingId) {
        User user = userRepo.findById(uid).orElseThrow(() -> new IllegalArgumentException("No valid user found"));
        PickUpBooking pickUpBooking = pickUpBookingRepo.findById(bookingId).orElseThrow(() -> new ResourceNotFoundException("No valid booking available"));
        if(!pickUpBooking.getUser().getUid().equals(uid)) {
            throw new UnAuthorizedAccessException("You are not allowed to cancel this booking");
        }
        if(pickUpBooking.getStatus().equals(BookingStatus.PENDING) || pickUpBooking.getStatus().equals(BookingStatus.CONFIRMED)) {
            pickUpBooking.setStatus(BookingStatus.CANCELLED);
            pickUpBooking.setCarDetails(null);
            pickUpBookingRepo.save(pickUpBooking);
            if(pickUpBooking.getCarDetails() != null) {
                PickUpCarDetails pickUpCarDetails = pickUpBooking.getCarDetails();
                pickUpCarDetails.setIsAvailable(true);
                pickUpCarRepo.save(pickUpCarDetails);
            }
        }

    }
}
