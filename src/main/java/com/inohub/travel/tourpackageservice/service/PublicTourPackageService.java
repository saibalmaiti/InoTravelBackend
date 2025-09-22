package com.inohub.travel.tourpackageservice.service;

import com.inohub.travel.carservice.enums.InclusionType;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.enums.QueryType;
import com.inohub.travel.common.repo.DestinationRepo;
import com.inohub.travel.tourpackageservice.dto.CreateTourBookingQueryDTO;
import com.inohub.travel.tourpackageservice.dto.TourPackageResponseDTO;
import com.inohub.travel.tourpackageservice.dto.TourPackageSearchResponse;
import com.inohub.travel.tourpackageservice.dto.TourPackageTypeResponseDTO;
import com.inohub.travel.tourpackageservice.entity.TourPackage;
import com.inohub.travel.tourpackageservice.entity.TourPackageInclusion;
import com.inohub.travel.tourpackageservice.entity.TourPackageSeasonPrice;
import com.inohub.travel.tourpackageservice.entity.TourPackageType;
import com.inohub.travel.tourpackageservice.enums.TourType;
import com.inohub.travel.tourpackageservice.mapper.TourPackageMapper;
import com.inohub.travel.tourpackageservice.repo.TourPackageRepo;
import com.inohub.travel.userquery.dto.CreateUserQueryDTO;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
import com.inohub.travel.userquery.service.UserQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicTourPackageService {
    private final DestinationRepo destinationRepo;
    private final TourPackageRepo tourPackageRepo;
    private final TourPackageMapper tourPackageMapper;
    private final UserQueryService userQueryService;

    public List<TourPackageSearchResponse> searchPackage(String area, Integer month, List<TourType> tourTypes, Integer duration) {
        List<Destination> destinations = destinationRepo.searchByNameOrState(area);
        log.info("Searching for destinations:{} in month: {}, duration: {}, tourTypes: {}", destinations, month, duration, tourTypes);
        return tourPackageRepo.searchTourPackages(destinations, month, duration, tourTypes);
    }

    public TourPackageResponseDTO getTourPackage(Long id) {
        TourPackage tourPackage = tourPackageRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Package Doesn't exists"));
        TourPackageResponseDTO tourPackageResponseDTO = new TourPackageResponseDTO();
        tourPackageResponseDTO.setId(tourPackage.getId());
        tourPackageResponseDTO.setTitle(tourPackage.getTitle());
        tourPackageResponseDTO.setDescription(tourPackage.getDescription());
        tourPackageResponseDTO.setDurationDays(tourPackage.getDurationDays());
        tourPackageResponseDTO.setThumbnailUrl(tourPackage.getThumbnailUrl());
        tourPackageResponseDTO.setPickupLocation(tourPackage.getPickupLocation());
        tourPackageResponseDTO.setDestination(tourPackageMapper.toDestinationDTO(tourPackage.getDestination()));
        tourPackageResponseDTO.setDropLocation(tourPackage.getDropLocation());
        tourPackageResponseDTO.setNote(tourPackage.getNote());
        tourPackageResponseDTO.setIsActive(tourPackage.getIsActive());
        tourPackageResponseDTO.setIncluded(tourPackage.getTourPackageInclusions().stream().filter(tourPackageInclusion -> tourPackageInclusion.getType() == InclusionType.INCLUDED).map(TourPackageInclusion::getDescription).toList());
        tourPackageResponseDTO.setExcluded(tourPackage.getTourPackageInclusions().stream().filter(tourPackageInclusion -> tourPackageInclusion.getType() == InclusionType.EXCLUDED).map(TourPackageInclusion::getDescription).toList());
        tourPackageResponseDTO.setItineraries(tourPackage.getTourPackageItineraries().stream().map(tourPackageMapper::toTourPackageItineraryResponseDTO).toList());
        tourPackageResponseDTO.setTourPackageTypes(tourPackage.getTourPackageTypes().stream().map(tourPackageType -> {
            TourPackageTypeResponseDTO tourPackageTypeResponseDTO = tourPackageMapper.toTourPackageTypeResponseDTO(tourPackageType);
            tourPackageTypeResponseDTO.setSampleHotelImageUrls(Arrays.stream(tourPackageType.getSampleHotelImageUrls().split(",")).toList());
            tourPackageTypeResponseDTO.setSampleCarImageUrls(Arrays.stream(tourPackageType.getSampleCarImageUrls().split(",")).toList());
            tourPackageTypeResponseDTO.setSeasonPrices(tourPackageType.getTourPackageSeasonPrices().stream().map(tourPackageMapper::toTourPackageSeasonPriceResponseDTO).toList());
            return tourPackageTypeResponseDTO;
        }).toList());
        return tourPackageResponseDTO;
    }

    public ResponseUserQueryDTO createTourBookingQuery(@Valid CreateTourBookingQueryDTO createTourBookingQueryDTO) {
        Integer journeyMonth = createTourBookingQueryDTO.getJourneyDate().getMonthValue();
        TourPackage tourPackage = tourPackageRepo.findById(createTourBookingQueryDTO.getPackageId()).orElseThrow(() -> new IllegalArgumentException("Package Doesn't Exists"));
        TourPackageType filteredPackageType = tourPackage.getTourPackageTypes().stream().filter(tourPackageType -> tourPackageType.getTourType() == createTourBookingQueryDTO.getTourType()).findFirst().orElseThrow(() -> new IllegalArgumentException("Package Type Doesn't Exist for the Package"));
        TourPackageSeasonPrice filteredSeasonPrice = filteredPackageType.getTourPackageSeasonPrices().stream().filter(tourPackageSeasonPrice ->
                ((tourPackageSeasonPrice.getStartMonth() <= journeyMonth && tourPackageSeasonPrice.getEndMonth() >= journeyMonth) && tourPackageSeasonPrice.getIsActive())).findFirst().orElseThrow(() -> new IllegalArgumentException("Package Not available for the time selected"));
        String subject = "Booking Enquiry for: " + tourPackage.getTitle();
        String messageTemplate = """
                I am interested in booking the "{Tour Package Name}" package.
                
                Details:
                Preferred Travel Date(s): {dd/MM/yyyy},
                Number of Travelers: {persons},
                Package Type: {packageType},
                Any special requirements: {specialRequest}
                
                ---ADMIN_META---
                Shown price: {shownPrice}
                """;
        String message = messageTemplate
                .replace("{Tour Package Name}", tourPackage.getTitle())
                .replace("{dd/MM/yyyy}", createTourBookingQueryDTO.getJourneyDate().toString())
                .replace("{persons}", createTourBookingQueryDTO.getNoOfPeople().toString())
                .replace("{packageType}", createTourBookingQueryDTO.getTourType().toString())
                .replace("{specialRequest}", createTourBookingQueryDTO.getNote() != null? createTourBookingQueryDTO.getNote() : "No Special Request.")
                .replace("{shownPrice}", filteredSeasonPrice.getPrice().toString());
        CreateUserQueryDTO createUserQueryDTO = new CreateUserQueryDTO();
        createUserQueryDTO.setName(createTourBookingQueryDTO.getName());
        createUserQueryDTO.setContact(createTourBookingQueryDTO.getContact());
        createUserQueryDTO.setSubject(subject);
        createUserQueryDTO.setMessage(message);
        ResponseUserQueryDTO responseUserQueryDTO = userQueryService.createQuery(createUserQueryDTO, null, QueryType.PACKAGE);
        responseUserQueryDTO.setMessage(responseUserQueryDTO.getMessage().split("---ADMIN_META---")[0]);
        return responseUserQueryDTO;
    }
}
