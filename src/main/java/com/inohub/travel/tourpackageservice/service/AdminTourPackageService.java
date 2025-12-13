package com.inohub.travel.tourpackageservice.service;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.repo.DestinationRepo;
import com.inohub.travel.tourpackageservice.dto.*;
import com.inohub.travel.tourpackageservice.entity.*;
import com.inohub.travel.tourpackageservice.mapper.TourPackageMapper;
import com.inohub.travel.tourpackageservice.repo.TourPackageInclusionRepo;
import com.inohub.travel.tourpackageservice.repo.TourPackageItineraryRepo;
import com.inohub.travel.tourpackageservice.repo.TourPackageRepo;
import com.inohub.travel.tourpackageservice.repo.TourPackageSeasonPriceRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminTourPackageService {
    private final DestinationRepo destinationRepo;
    private final TourPackageSeasonPriceRepo tourPackageSeasonPriceRepo;
    private final TourPackageItineraryRepo tourPackageItineraryRepo;
    private final TourPackageInclusionRepo tourPackageInclusionRepo;
    private final TourPackageRepo tourPackageRepo;
    private final TourPackageMapper tourPackageMapper;

    public void createTourPackage(TourPackageCreateDTO tourPackageCreateDTO) {
        validateTourPackage(tourPackageCreateDTO);
        //check the name and state combination is present or not if not map and save
        DestinationDTO destinationDTO = tourPackageCreateDTO.getDestination();
        Destination destination = destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(destinationDTO.getName(), destinationDTO.getState())
                .orElseGet(() -> {
                    try {
                        return destinationRepo.save(tourPackageMapper.toDestination(destinationDTO));
                    } catch (DataIntegrityViolationException e) {
                        return destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(destinationDTO.getName(), destinationDTO.getState()).orElseThrow();
                    }
                });
        TourPackage tourPackage = tourPackageMapper.toTourPackage(tourPackageCreateDTO);
        tourPackage.setDestination(destination);

        //create the itinerary
        List<TourPackageItinerary> tourPackageItineraries = tourPackageCreateDTO.getItineraries().stream().map(tourPackageItineraryDTO -> {
            TourPackageItinerary tourPackageItinerary = tourPackageMapper.toTourPackageItinerary(tourPackageItineraryDTO);
            tourPackageItinerary.setTourPackage(tourPackage);
            return tourPackageItinerary;
        }).toList();
        tourPackage.setTourPackageItineraries(tourPackageItineraries);

        //create included and exclude
        List<TourPackageInclusion> tourPackageInclusions = tourPackageCreateDTO.getInclusions().stream().map(tourPackageInclusionDTO -> {
            TourPackageInclusion tourPackageInclusion = tourPackageMapper.toTourPackageInclusion(tourPackageInclusionDTO);
            tourPackageInclusion.setTourPackage(tourPackage);
            return tourPackageInclusion;
        }).toList();
        tourPackage.setTourPackageInclusions(tourPackageInclusions);

        //create package type and their prices
        List<TourPackageType> tourPackageTypes = tourPackageCreateDTO.getTypes().stream().map(tourPackageTypeDTO -> {
            TourPackageType tourPackageType = tourPackageMapper.toTourPackageType(tourPackageTypeDTO);
            List<TourPackageSeasonPrice> tourPackageSeasonPrices = tourPackageTypeDTO.getSeasonPrices().stream().map(tourPackageSeasonPriceDTO -> {
                TourPackageSeasonPrice tourPackageSeasonPrice = tourPackageMapper.toTourPackageSeasonPrice(tourPackageSeasonPriceDTO);
                tourPackageSeasonPrice.setTourPackageType(tourPackageType);
                return tourPackageSeasonPrice;
            }).toList();
            tourPackageType.setTourPackageSeasonPrices(tourPackageSeasonPrices);
            tourPackageType.setTourPackage(tourPackage);
            return tourPackageType;
        }).toList();
        tourPackage.setTourPackageTypes(tourPackageTypes);

        tourPackageRepo.save(tourPackage);
    }

    private void validateTourPackage(TourPackageCreateDTO tourPackageCreateDTO) {
        if (tourPackageCreateDTO.getDurationDays() != tourPackageCreateDTO.getItineraries().size())
            throw new IllegalArgumentException("Duration days must be equal to number of itineraries");
        for (TourPackageTypeDTO tourPackageTypeDTO : tourPackageCreateDTO.getTypes()) {
            List<TourPackageSeasonPriceDTO> seasonPrices = tourPackageTypeDTO.getSeasonPrices();
            int startMonth = seasonPrices.stream().mapToInt(TourPackageSeasonPriceDTO::getStartMonth).min().orElseThrow(() -> new IllegalArgumentException("No season prices provided"));
            int endMonth = seasonPrices.stream().mapToInt(TourPackageSeasonPriceDTO::getStartMonth).max().orElseThrow(() -> new IllegalArgumentException("No season prices provided"));
            if (startMonth != 1 || endMonth != 12) {
                throw new IllegalArgumentException("Season prices must cover from month 1 to month 12");
            }
        }
    }

    public PaginatedResponse<TourPackageListResponseDTO> getTourPackage(Pageable pageable) {
        Page<TourPackage> tourPackagePage = tourPackageRepo.findAll(pageable);
        List<TourPackageListResponseDTO> tourPackageListResponseDTOS = tourPackagePage.getContent().stream().map(tourPackageMapper::toTourPackageListResponseDTO).toList();
        return new PaginatedResponse<>(
                tourPackageListResponseDTOS,
                tourPackagePage.getNumber(),
                tourPackagePage.getSize(),
                tourPackagePage.getTotalElements(),
                tourPackagePage.getTotalPages(),
                tourPackagePage.isLast()
        );
    }

    public void changeCarPackageStatus(long id, boolean status) {
        TourPackage tourPackage = tourPackageRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("TourPackage not found"));
        tourPackage.setIsActive(status);
        tourPackageRepo.save(tourPackage);
    }


    public void changeTourPackageSeasonStatus(long id, boolean status) {
        TourPackageSeasonPrice tourPackageSeasonPrice = tourPackageSeasonPriceRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Season pass details not found"));
        tourPackageSeasonPrice.setIsActive(status);
        tourPackageSeasonPriceRepo.save(tourPackageSeasonPrice);
    }

    @Transactional
    public void updateTourPackage(UpdateTourPackageRequestDTO updateTourPackageRequestDTO) {
        TourPackage tourPackage = tourPackageRepo.findById(updateTourPackageRequestDTO.getPackageId()).orElseThrow(() -> new IllegalArgumentException("Tour package not found"));
        if (updateTourPackageRequestDTO.getTitle() != null)
            tourPackage.setTitle(updateTourPackageRequestDTO.getTitle());
        if(updateTourPackageRequestDTO.getDescription() != null)
            tourPackage.setDescription(updateTourPackageRequestDTO.getDescription());
        if(updateTourPackageRequestDTO.getDropLocation() != null)
            tourPackage.setDropLocation(updateTourPackageRequestDTO.getDropLocation());
        if(updateTourPackageRequestDTO.getPickupLocation() != null)
            tourPackage.setPickupLocation(updateTourPackageRequestDTO.getPickupLocation());
        if(updateTourPackageRequestDTO.getThumbnailUrl() != null)
            tourPackage.setThumbnailUrl(updateTourPackageRequestDTO.getThumbnailUrl());
        if (updateTourPackageRequestDTO.getDestination() != null) {
            DestinationDTO destinationDTO = updateTourPackageRequestDTO.getDestination();
            Destination destination = destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(destinationDTO.getName(), destinationDTO.getState())
                    .orElseGet(() -> {
                        try {
                            return destinationRepo.save(tourPackageMapper.toDestination(destinationDTO));
                        } catch (DataIntegrityViolationException e) {
                            return destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(destinationDTO.getName(), destinationDTO.getState()).orElseThrow();
                        }
                    });
            tourPackage.setDestination(destination);
        }
        if(updateTourPackageRequestDTO.getItineraries() != null) {
            validateItineraryUpdate(tourPackage.getDurationDays(), updateTourPackageRequestDTO.getItineraries());
            tourPackageItineraryRepo.deleteAllByTourPackage(tourPackage);
            List<TourPackageItinerary> tourPackageItineraries = updateTourPackageRequestDTO.getItineraries().stream().map(tourPackageItineraryDTO -> {
                TourPackageItinerary tourPackageItinerary = tourPackageMapper.toTourPackageItinerary(tourPackageItineraryDTO);
                tourPackageItinerary.setTourPackage(tourPackage);
                return tourPackageItinerary;
            }).collect(Collectors.toList());
            tourPackage.setTourPackageItineraries(tourPackageItineraries);
        }
        if(updateTourPackageRequestDTO.getInclusions() != null) {
            tourPackageInclusionRepo.deleteAllByTourPackage(tourPackage);
            List<TourPackageInclusion> tourPackageInclusions = updateTourPackageRequestDTO.getInclusions().stream().map(tourPackageInclusionDTO -> {
                TourPackageInclusion tourPackageInclusion = tourPackageMapper.toTourPackageInclusion(tourPackageInclusionDTO);
                tourPackageInclusion.setTourPackage(tourPackage);
                return tourPackageInclusion;
            }).collect(Collectors.toList());
            tourPackage.setTourPackageInclusions(tourPackageInclusions);
        }
        tourPackageRepo.save(tourPackage);
    }

    private void validateItineraryUpdate(Integer durationDays, List<TourPackageItineraryDTO> itineraryDTOS) {
        if (durationDays != itineraryDTOS.size())
            throw new IllegalArgumentException("Duration days must be equal to number of itineraries");
    }
}
