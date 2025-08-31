package com.inohub.travel.carservice.service;

import com.inohub.travel.carservice.dto.CarDetailsResponse;
import com.inohub.travel.carservice.dto.CarPackageDetailsResponse;
import com.inohub.travel.carservice.dto.CarPackageSearchResponse;
import com.inohub.travel.carservice.dto.SeasonPriceResponse;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.carservice.enums.CarType;
import com.inohub.travel.carservice.enums.InclusionType;
import com.inohub.travel.carservice.mapper.CarPackageMapper;
import com.inohub.travel.carservice.repo.*;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.repo.DestinationRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicCarPackageService {
    private final DestinationRepo destinationRepo;
    private final CarPackageRepo carPackageRepo;
    private final CarPackageItineraryRepo carPackageItineraryRepo;
    private final CarPackageInclusionRepo carPackageInclusionRepo;
    private final CarPackageCarTypeRepo carPackageCarTypeRepo;
    private final CarPackageSeasonPriceRepo carPackageSeasonPriceRepo;
    private final CarPackageMapper carPackageMapper;

    public List<String> getDestinations() {
        List<String> destinations = destinationRepo.findAll().stream()
                .map(destination -> (destination.getName() + ", " + destination.getState())).toList();
        return destinations.isEmpty() ? List.of() : destinations;
    }

    public List<String> getStates() {
        List<String> states = destinationRepo.findAll().stream()
                .map(Destination::getState).distinct().toList();
        return states.isEmpty() ? List.of() : states;
    }

    public List<CarPackageSearchResponse> searchPackage(String area, Integer month, List<CarType> carTypes, Integer duration) {
        List<Destination> destinations = destinationRepo.searchByNameOrState(area);
        log.info("Searching for destinations:{} in month: {}, duration: {}, cars: {}", destinations, month, duration, carTypes);
        return carPackageRepo.searchCarPackages(destinations, month, duration, carTypes);

    }

    @Transactional
    public CarPackageDetailsResponse getCarPackageDetails(Long id) {
        CarPackage carPackage = carPackageRepo.findById(id).orElseThrow(()-> new IllegalArgumentException("Package Doesn't exists"));
        List<CarPackageItinerary> carPackageItineraries = carPackageItineraryRepo.findAllByCarPackage(carPackage);
        List<CarPackageInclusion> carPackageInclusions = carPackageInclusionRepo.findAllByCarPackage(carPackage);
        List<CarPackageCarType>  carPackageCarTypes = carPackageCarTypeRepo.findAllByCarPackage(carPackage);
        //creating the response
        CarPackageDetailsResponse carPackageDetailsResponse = new CarPackageDetailsResponse();
        carPackageDetailsResponse.setPackageId(carPackage.getId());
        carPackageDetailsResponse.setTitle(carPackage.getTitle());
        carPackageDetailsResponse.setDescription(carPackage.getDescription());
        carPackageDetailsResponse.setDurationDays(carPackage.getDurationDays());
        carPackageDetailsResponse.setThumbnailUrl(carPackage.getThumbnailUrl());
        carPackageDetailsResponse.setPickupLocation(carPackage.getPickupLocation());
        carPackageDetailsResponse.setDropLocation(carPackage.getDropLocation());
        carPackageDetailsResponse.setDestination(carPackage.getDestination());
        carPackageDetailsResponse.setIncludedFeatures(carPackageInclusions.stream().filter(cp-> cp.getType()== InclusionType.INCLUDED).map(carPackageMapper::toPackageInclusionResponse).toList());
        carPackageDetailsResponse.setExcludedFeatures(carPackageInclusions.stream().filter(cp-> cp.getType()== InclusionType.EXCLUDED).map(carPackageMapper::toPackageInclusionResponse).toList());
        carPackageDetailsResponse.setItineraries(carPackageItineraries.stream().map(carPackageMapper::toItineraryResponse).toList());
        carPackageDetailsResponse.setCarDetails(carPackageCarTypes.stream().map(carPackageCarType -> {
            CarDetailsResponse carDetailsResponse = carPackageMapper.toCarDetailsResponse(carPackageCarType.getCarType());
            List<CarPackageSeasonPrice> carPackageSeasonPrices = carPackageSeasonPriceRepo.findAllByCarPackageCarType(carPackageCarType);
            List<SeasonPriceResponse> seasonPriceResponses = carPackageSeasonPrices.stream().map(carPackageMapper::toSeasonPriceResponse).toList();
            carDetailsResponse.setCarPrices(seasonPriceResponses);
            return carDetailsResponse;
        }).toList());

        return carPackageDetailsResponse;
    }
}
