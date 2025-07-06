package com.example.travelbookingbackend.hotelservice.service;

import com.example.travelbookingbackend.common.dto.PaginatedResponse;
import com.example.travelbookingbackend.common.entity.Location;
import com.example.travelbookingbackend.common.exception.InvalidRequestException;
import com.example.travelbookingbackend.common.repo.LocationRepo;
import com.example.travelbookingbackend.hotelservice.dto.HotelSearchResultDTO;
import com.example.travelbookingbackend.hotelservice.entity.Hotel;
import com.example.travelbookingbackend.hotelservice.entity.HotelTag;
import com.example.travelbookingbackend.hotelservice.mapper.HotelMapper;
import com.example.travelbookingbackend.hotelservice.repo.HotelRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicHotelService {
    private final HotelRepo hotelRepo;
    private final LocationRepo locationRepo;
    private final HotelMapper hotelMapper;

    public PaginatedResponse<HotelSearchResultDTO> searchHotels(String locationKeyword, LocalDate checkIn, LocalDate checkOut,
                                                                int requiredRooms, Pageable pageable) {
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
        Page<Hotel> hotelSearchResult = hotelRepo.findHotelsWithAvailability(matchedLocations, checkIn, checkOut, requiredRooms, pageable);
        List<HotelSearchResultDTO> hotelDTOs = hotelSearchResult.getContent().stream()
                .map(hotel -> {
                    HotelSearchResultDTO dto = hotelMapper.toHotelSearchResultDTO(hotel);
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

}
