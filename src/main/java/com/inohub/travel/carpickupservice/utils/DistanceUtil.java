package com.inohub.travel.carpickupservice.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inohub.travel.carpickupservice.dto.MapsResponseDTO;
import com.inohub.travel.carpickupservice.utils.request.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class DistanceUtil {

    private static final double EARTH_RADIUS_KM = 6371.0;

    @Value("${google.map.api.key}")
    private String apiKey;

    private final WebClient webClient;

    public double calculateHillDistanceKm(
            double lat1, double lon1,
            double lat2, double lon2) {

        // Haversine
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2)
                * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double straightKm = EARTH_RADIUS_KM * c;

        // --- Dynamic hill calibration ---
        double latDiff = Math.abs(lat2 - lat1);
        double lonDiff = Math.abs(lon2 - lon1);

        // Curvature proxy (zig-zag roads)
        double curvatureFactor = 1.0 + (lonDiff * 4);

        // Slope proxy (steep climbs)
        double slopeFactor = 1.0 + (latDiff * 6);

        // Base multiplier for hilly terrain
        double baseMultiplier = 1.2;

        double hillMultiplier = baseMultiplier
                + (curvatureFactor - 1)
                + (slopeFactor - 1);

        // Safety bounds
        hillMultiplier = Math.min(Math.max(hillMultiplier, 1.4), 2.4);

        return straightKm * hillMultiplier;
    }

    public MapsResponseDTO calculateHillDistanceKmUsingGoogleMap(
            double sourceLat,
            double sourceLng,
            double destLat,
            double destLng) {
        ComputeRoutesRequest request = buildRequest(
                sourceLat, sourceLng, destLat, destLng
        );

        return webClient.post()
                .uri("/directions/v2:computeRoutes")
                .header("X-Goog-Api-Key", apiKey)
                .header("X-Goog-FieldMask",
                        "routes.duration,routes.distanceMeters,routes.polyline.encodedPolyline")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(MapsResponseDTO.class)
                .block();

    }

    private ComputeRoutesRequest buildRequest(
            double srcLat, double srcLng,
            double dstLat, double dstLng
    ) {

        ComputeRoutesRequest request = new ComputeRoutesRequest();
        LatLng src = new LatLng(srcLat, srcLng);
        LatLng dst = new LatLng(dstLat, dstLng);
        Location srcLocation = new Location(src);
        Location dstLocation = new Location(dst);
        LocationWrapper srcLocationWrapper = new LocationWrapper(srcLocation);
        LocationWrapper dstLocationWrapper = new LocationWrapper(dstLocation);
        request.setOrigin(srcLocationWrapper);
        request.setDestination(dstLocationWrapper);
        request.setTravelMode("DRIVE");
        request.setRoutingPreference("TRAFFIC_AWARE");
        request.setComputeAlternativeRoutes(false);
        request.setLanguageCode("en-US");
        request.setUnits("METRIC");

        RouteModifiers modifiers = new RouteModifiers();
        modifiers.setAvoidFerries(false);
        modifiers.setAvoidHighways(false);
        modifiers.setAvoidTolls(false);

        request.setRouteModifiers(modifiers);

        return request;
    }


}
