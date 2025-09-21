package com.inohub.travel.tourpackageservice.service;

import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.repo.DestinationRepo;
import com.inohub.travel.tourpackageservice.dto.TourPackageSearchResponse;
import com.inohub.travel.tourpackageservice.enums.TourType;
import com.inohub.travel.tourpackageservice.repo.TourPackageRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicTourPackageService {
    private final DestinationRepo destinationRepo;
    private final TourPackageRepo tourPackageRepo;

    public List<TourPackageSearchResponse> searchPackage(String area, Integer month, List<TourType> tourTypes, Integer duration) {
        List<Destination> destinations = destinationRepo.searchByNameOrState(area);
        log.info("Searching for destinations:{} in month: {}, duration: {}, tourTypes: {}", destinations, month, duration, tourTypes);
        return tourPackageRepo.searchTourPackages(destinations, month, duration, tourTypes);

    }
}
