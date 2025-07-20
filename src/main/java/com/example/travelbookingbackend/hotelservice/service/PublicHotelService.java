package com.example.travelbookingbackend.hotelservice.service;

import com.example.travelbookingbackend.common.dto.PaginatedResponse;
import com.example.travelbookingbackend.common.entity.Location;
import com.example.travelbookingbackend.common.enums.LedgerStatus;
import com.example.travelbookingbackend.common.exception.InvalidRequestException;
import com.example.travelbookingbackend.common.repo.LocationRepo;
import com.example.travelbookingbackend.hotelservice.dto.HotelResponseDTO;
import com.example.travelbookingbackend.hotelservice.dto.HotelSearchResultDTO;
import com.example.travelbookingbackend.hotelservice.dto.PublicHotelResponseDTO;
import com.example.travelbookingbackend.hotelservice.dto.RoomResponseDTO;
import com.example.travelbookingbackend.hotelservice.entity.Hotel;
import com.example.travelbookingbackend.hotelservice.entity.HotelTag;
import com.example.travelbookingbackend.hotelservice.entity.Room;
import com.example.travelbookingbackend.hotelservice.mapper.HotelMapper;
import com.example.travelbookingbackend.hotelservice.mapper.RoomMapper;
import com.example.travelbookingbackend.hotelservice.repo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicHotelService {
    private final HotelRepo hotelRepo;
    private final LocationRepo locationRepo;
    private final RoomRepo roomRepo;
    private final RoomBookingLedgeV2rRepo roomBookingLedgerRepo;
    private final HotelMapper hotelMapper;
    private final RoomMapper roomMapper;

    public PaginatedResponse<HotelSearchResultDTO> searchHotels(String locationKeyword, LocalDate checkIn, LocalDate checkOut,
                                                                int requiredRooms, Double minPrice, Double maxPrice, List<String> tags, List<String> amenities, Pageable pageable) {
        //validate dates
        if (checkIn == null || checkOut == null || checkIn.isAfter(checkOut) || checkIn.isBefore(LocalDate.now()) || checkIn.isEqual(checkOut)) {
            throw new InvalidRequestException("Invalid check-in or check-out dates");
        }
        if (requiredRooms <= 0)
            throw new InvalidRequestException("Required Rooms must be greater than 0");
        if (locationKeyword == null || locationKeyword.isEmpty())
            throw new InvalidRequestException("Put some valid location");
        // 1. Try matching location across different levels
        List<Location> matchedLocations = locationRepo.findMatchingLocations(locationKeyword.toLowerCase());
        log.info("Found {} matching locations", matchedLocations.size());
        if (matchedLocations.isEmpty()) {
            return new PaginatedResponse<>(
                    List.of(), pageable.getPageNumber(), pageable.getPageSize(),
                    0, 0, true
            );
        }
        Page<Hotel> hotelSearchResult = hotelRepo.findHotelsWithAvailability(matchedLocations, checkIn, checkOut, requiredRooms, minPrice, maxPrice, tags, amenities, pageable);
        List<HotelSearchResultDTO> hotelDTOs = hotelSearchResult.getContent().stream()
                .map(hotel -> {
                    HotelSearchResultDTO dto = hotelMapper.toHotelSearchResultDTO(hotel);
                    dto.setStartingPrice(getStartingRoomPrice(hotel, minPrice, maxPrice));
                    dto.setAvailable(true);
                    dto.setTags(hotel.getTags().stream().map(HotelTag::getName).toList());
                    return dto;
                })
                .toList();
        return new PaginatedResponse<>(
                hotelDTOs,
                hotelSearchResult.getNumber(),
                hotelSearchResult.getSize(),
                hotelSearchResult.getTotalElements(),
                hotelSearchResult.getTotalPages(),
                hotelSearchResult.isLast()
        );
    }
    private double getStartingRoomPrice(Hotel hotel, Double minPrice, Double maxPrice) {
        return hotel.getRooms().stream()
                .map(room -> room.getPricePerNight().doubleValue())
                .filter(price ->
                        (minPrice == null || price >= minPrice) &&
                                (maxPrice == null || price <= maxPrice)
                )
                .min(Double::compareTo)
                .orElse(0.0);
    }

    public PublicHotelResponseDTO getHotelById(Long id, LocalDate checkIn, LocalDate checkOut) {
        Hotel hotel = hotelRepo.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Hotel not found"));
        List<Room> rooms = roomRepo.findByHotelId(id);
        List<RoomResponseDTO> roomResponseDTOs = roomMapper.toDtoList(rooms);
        Map<Long, Integer> availableRoomCounts = calculateMaxAvailableRoomsInRange(rooms, checkIn, checkOut);
        log.info("Room Availability {} ", availableRoomCounts);
        roomResponseDTOs.forEach(roomResponseDTO -> {roomResponseDTO.setTotalRooms(availableRoomCounts.get(roomResponseDTO.getId()));});
        PublicHotelResponseDTO publicHotelResponseDTO = hotelMapper.toPublicHotelResponseDTO(hotel);
        publicHotelResponseDTO.setRooms(roomResponseDTOs);
        return publicHotelResponseDTO;
    }

    public List<String> getLocations() {
        List<Location> locations = locationRepo.findAll();
        return Stream.of(
                        locations.stream().map(Location::getArea),
                        locations.stream().map(Location::getCity),
                        locations.stream().map(Location::getDistrict)
                )
                .flatMap(Function.identity()).distinct().collect(Collectors.toList());
    }

    private Map<Long, Integer> calculateMaxAvailableRoomsInRange(List<Room> rooms,
                                                                 LocalDate checkIn,
                                                                 LocalDate checkOut) {
        List<Long> roomIds = rooms.stream().map(Room::getId).toList();

        List<Object[]> ledgerSummaries = roomBookingLedgerRepo
                .findBookedCountsForRoomsInRange(roomIds, checkIn, checkOut.minusDays(1),
                        List.of(LedgerStatus.PENDING, LedgerStatus.CONFIRMED));

        // Create map: roomId → (date → booked count)
        Map<Long, Map<LocalDate, Integer>> roomToDateBookings = new HashMap<>();
        for (Object[] summary : ledgerSummaries) {
            roomToDateBookings
                    .computeIfAbsent((Long) summary[0], k -> new HashMap<>())
                    .put((LocalDate) summary[1], ((Long) summary[2]).intValue());
        }

        // Now compute available per room
        Map<Long, Integer> roomIdToMinAvailableMap = new HashMap<>();

        for (Room room : rooms) {
            int total = room.getTotalRooms();
            Long roomId = room.getId();
            Map<LocalDate, Integer> dateToBooked = roomToDateBookings.getOrDefault(roomId, Map.of());

            int minAvailable = Integer.MAX_VALUE;

            for (LocalDate date : checkIn.datesUntil(checkOut).toList()) {
                int booked = dateToBooked.getOrDefault(date, 0);
                //log.info("room id {} Booked {} on {}",roomId, booked, date);
                int available = total - booked;
                minAvailable = Math.min(minAvailable, available);

                if (minAvailable == 0) break; // Early exit
            }

            roomIdToMinAvailableMap.put(roomId, minAvailable == Integer.MAX_VALUE ? total : minAvailable);
        }

        return roomIdToMinAvailableMap;
    }



}
