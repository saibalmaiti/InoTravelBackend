package com.inohub.travel.tourpackageservice.service;

import com.inohub.travel.carservice.enums.InclusionType;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.repo.DestinationRepo;
import com.inohub.travel.tourpackageservice.dto.TourPackageResponseDTO;
import com.inohub.travel.tourpackageservice.dto.TourPackageSearchResponse;
import com.inohub.travel.tourpackageservice.dto.TourPackageTypeResponseDTO;
import com.inohub.travel.tourpackageservice.entity.TourPackage;
import com.inohub.travel.tourpackageservice.entity.TourPackageInclusion;
import com.inohub.travel.tourpackageservice.enums.TourType;
import com.inohub.travel.tourpackageservice.mapper.TourPackageMapper;
import com.inohub.travel.tourpackageservice.repo.TourPackageRepo;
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

    public List<TourPackageSearchResponse> searchPackage(String area, Integer month, List<TourType> tourTypes, Integer duration) {
        List<Destination> destinations = destinationRepo.searchByNameOrState(area);
        log.info("Searching for destinations:{} in month: {}, duration: {}, tourTypes: {}", destinations, month, duration, tourTypes);
        return tourPackageRepo.searchTourPackages(destinations, month, duration, tourTypes);
    }

    public TourPackageResponseDTO getTourPackage(Long id) {
        TourPackage tourPackage = tourPackageRepo.findById(id).orElseThrow(()->new IllegalArgumentException("Package Doesn't exists"));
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
        tourPackageResponseDTO.setIncluded(tourPackage.getTourPackageInclusions().stream().filter(tourPackageInclusion -> tourPackageInclusion.getType()== InclusionType.INCLUDED).map(TourPackageInclusion::getDescription).toList());
        tourPackageResponseDTO.setExcluded(tourPackage.getTourPackageInclusions().stream().filter(tourPackageInclusion -> tourPackageInclusion.getType()== InclusionType.EXCLUDED).map(TourPackageInclusion::getDescription).toList());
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
}
