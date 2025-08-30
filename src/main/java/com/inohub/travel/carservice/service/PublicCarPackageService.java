package com.inohub.travel.carservice.service;

import com.inohub.travel.carservice.dto.CarPackageSearchResponse;
import com.inohub.travel.carservice.enums.CarType;
import com.inohub.travel.carservice.repo.CarPackageCarTypeRepo;
import com.inohub.travel.carservice.repo.CarPackageRepo;
import com.inohub.travel.carservice.repo.CarPackageSeasonPriceRepo;
import com.inohub.travel.carservice.repo.CarTypeRepo;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.repo.DestinationRepo;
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
    private final CarPackageCarTypeRepo carPackageCarTypeRepo;
    private final CarPackageSeasonPriceRepo carPackageSeasonPriceRepo;
    private final CarTypeRepo carTypeRepo;

    public List<String> getDestinations() {
        List<String> destinations = destinationRepo.findAll().stream()
                .map(destination -> (destination.getName() + ", " + destination.getState())).toList();
        return destinations.isEmpty() ? List.of() : destinations;
    }

    public List<String> getStates() {
        List<String> states = destinationRepo.findAll().stream()
                .map(Destination::getState).toList();
        return states.isEmpty() ? List.of() : states;
    }

    public List<CarPackageSearchResponse> searchPackage(String area, Integer month, CarType carType, Integer duration) {
        List<Destination> destinations = destinationRepo.searchByNameOrState(area);
        List<com.inohub.travel.carservice.entity.CarType> carTypes = null;
        if (carType != null)
            carTypes = carTypeRepo.findAllByCarType(carType);
        log.info("Searching for destinations:{} in month: {}, duration: {}, cars: {}", destinations, month, duration, carTypes);
        return carPackageRepo.searchCarPackages(destinations, month, duration, carTypes);

    }
}
