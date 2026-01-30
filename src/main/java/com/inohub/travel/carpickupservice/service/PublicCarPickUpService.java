package com.inohub.travel.carpickupservice.service;

import com.inohub.travel.carpickupservice.dto.MapsResponseDTO;
import com.inohub.travel.carpickupservice.dto.PickUpRouteSearchResponse;
import com.inohub.travel.carpickupservice.dto.RouteDTO;
import com.inohub.travel.carpickupservice.entity.PickUpDropLocations;
import com.inohub.travel.carpickupservice.entity.PickupRoute;
import com.inohub.travel.carpickupservice.repo.PublicCarPickUpRouteRepo;
import com.inohub.travel.carpickupservice.utils.DistanceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicCarPickUpService {
    private final PublicCarPickUpRouteRepo publicCarPickUpRouteRepo;
    private final DistanceUtil distanceUtil;

    public List<PickUpRouteSearchResponse> getPickupRoute(Long pickUpLocationId, Long dropLocationId, Integer numberOfPeople) {
        List<PickupRoute> pickupRoutes = publicCarPickUpRouteRepo.findAvailableRoutes(pickUpLocationId, dropLocationId, numberOfPeople);
        if (pickupRoutes.isEmpty()) {
            throw new IllegalArgumentException("No routes available for the desired criteria");
        }
        log.info("Number of routes available for the desired criteria: {}", pickupRoutes.size());
        return pickupRoutes.stream().map(pickupRoute -> toRouteSearchResponse(pickupRoute, pickUpLocationId, dropLocationId)).toList();
    }

    private PickUpRouteSearchResponse toRouteSearchResponse(PickupRoute pickupRoute, Long pickUpLocationId, Long dropLocationId) {
        PickUpRouteSearchResponse pickupRouteSearchResponse = new PickUpRouteSearchResponse();
        pickupRouteSearchResponse.setRouteId(pickupRoute.getId());
        pickupRouteSearchResponse.setName(pickupRoute.getName());
        pickupRouteSearchResponse.setNumberOfPeople(pickupRoute.getNumberOfPeople());
        Optional<PickUpDropLocations> pickUpLocation = pickupRoute.getPickUpLocations().stream().filter(location -> location.getId().equals(pickUpLocationId)).findFirst();
        Optional<PickUpDropLocations> dropLocation = pickupRoute.getDropLocations().stream().filter(location -> location.getId().equals(dropLocationId)).findFirst();
        if (pickUpLocation.isPresent() && dropLocation.isPresent()) {
            MapsResponseDTO mapsResponseDTO = distanceUtil.calculateHillDistanceKmUsingGoogleMap(pickUpLocation.get().getLat(), pickUpLocation.get().getLng(), dropLocation.get().getLat(), dropLocation.get().getLng());
            if (mapsResponseDTO != null && mapsResponseDTO.getRoutes() != null && !mapsResponseDTO.getRoutes().isEmpty()) {
                RouteDTO route = mapsResponseDTO.getRoutes().get(0);
                double distance = (route.getDistanceMeters() / 1000.0);
                log.info("Distance of pickup & drop location in km: {}", distance);
                pickupRouteSearchResponse.setPrice(pickupRoute.getBasePrice() + (distance * pickupRoute.getPerKmRate()));
                pickupRouteSearchResponse.setDistance(distance);
                pickupRouteSearchResponse.setEncodedPolyline(route.getPolyline().getEncodedPolyline());
            } else {
                throw new IllegalArgumentException("Google maps api error while finding available routes");
            }
            pickupRouteSearchResponse.setPickUpLocation(pickUpLocation.get().getName());
            pickupRouteSearchResponse.setDropLocation(dropLocation.get().getName());
        } else {
            throw new IllegalArgumentException("Internal error while finding available routes");
        }
        return pickupRouteSearchResponse;
    }
}
